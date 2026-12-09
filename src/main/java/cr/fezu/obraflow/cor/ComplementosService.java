package cr.fezu.obraflow.cor;
import cr.fezu.obraflow.gdu.*;
import jakarta.persistence.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import java.math.BigDecimal;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
@Service @Transactional(readOnly=true)
public class ComplementosService {
    private final CoreService core; private final UsuarioRepository usuarios; private final MotorRiesgo motor;
    @PersistenceContext EntityManager em;
    public ComplementosService(CoreService core,UsuarioRepository usuarios,MotorRiesgo motor){this.core=core;this.usuarios=usuarios;this.motor=motor;}
    private Usuario actor(String u){Usuario a=usuarios.findByUsername(u).orElseThrow(()->new AccessDeniedException("Cuenta inválida"));if(!a.isActivo()||a.isBloqueado())throw new AccessDeniedException("Cuenta no disponible");return a;}
    private void rol(String u,Rol r){if(actor(u).getRol()!=r)throw new AccessDeniedException("Operación no autorizada");}
    private <T> List<T> lista(Class<T> c,Long obra){return em.createQuery("select x from "+c.getSimpleName()+" x where x.obraId=:o order by x.id desc",c).setParameter("o",obra).getResultList();}
    private <T> T registro(Class<T> c,Long id){T x=em.find(c,id);if(x==null)throw new IllegalArgumentException("Registro no encontrado.");return x;}
    private void alcance(Long a,Long b){if(!Objects.equals(a,b))throw new AccessDeniedException("Registro fuera de la obra");}
    private BigDecimal cantidad(BigDecimal q){if(q==null||q.signum()<=0||q.scale()>3||q.compareTo(new BigDecimal("99999999999.999"))>0)throw new IllegalArgumentException("Cantidad positiva, máximo tres decimales.");return q;}
    public List<TrabajadorObra> personal(String u,Long o){core.obtenerObra(u,o);return lista(TrabajadorObra.class,o);}
    public List<MaterialObra> materiales(String u,Long o){core.obtenerObra(u,o);return lista(MaterialObra.class,o);}
    public List<MovimientoInsumo> movimientos(String u,Long o){core.obtenerObra(u,o);return lista(MovimientoInsumo.class,o);}
    public List<NecesidadInsumo> necesidades(String u,Long o){core.obtenerObra(u,o);return lista(NecesidadInsumo.class,o);}
    @Transactional public void trabajador(String u,Long o,String nombre,Oficio oficio){core.obtenerObra(u,o);TrabajadorObra x=new TrabajadorObra();x.obraId=o;x.nombre=CoreReglas.texto(nombre,120,"Nombre",true);x.oficio=Objects.requireNonNull(oficio);em.persist(x);}
    @Transactional public void disponibilidad(String u,Long o,Long id,boolean disponible){core.obtenerObra(u,o);TrabajadorObra x=registro(TrabajadorObra.class,id);alcance(x.obraId,o);x.disponible=disponible;}
    @Transactional public void material(String u,Long o,String nombre,String unidad,String ubicacion){core.obtenerObra(u,o);MaterialObra x=new MaterialObra();x.obraId=o;x.nombre=CoreReglas.texto(nombre,100,"Material",true);x.unidad=CoreReglas.texto(unidad,30,"Unidad",true);x.ubicacion=CoreReglas.texto(ubicacion,120,"Ubicación",true);em.persist(x);}
    @Transactional public void movimiento(String u,Long o,Long id,BigDecimal q,boolean salida,String motivo){core.obtenerObra(u,o);MaterialObra x=em.find(MaterialObra.class,id,LockModeType.PESSIMISTIC_WRITE);if(x==null)throw new IllegalArgumentException("Material no encontrado");alcance(x.obraId,o);q=cantidad(q);if(salida)q=q.negate();BigDecimal saldo=x.saldo.add(q);if(saldo.signum()<0||saldo.compareTo(new BigDecimal("99999999999.999"))>0)throw new IllegalArgumentException("Saldo insuficiente o fuera de rango.");x.saldo=saldo;MovimientoInsumo m=new MovimientoInsumo();m.obraId=o;m.materialId=id;m.cantidad=q;m.motivo=CoreReglas.texto(motivo,200,"Motivo",true);m.autor=u;m.momento=LocalDateTime.now();em.persist(m);}
    @Transactional public void necesidad(String u,Long o,Long t,Long m,BigDecimal q){Ticket ticket=core.obtenerTicket(u,o,t);if(ticket.isCancelado()||ticket.getEstado()==EstadoTicket.COMPLETADO)throw new IllegalArgumentException("Ticket cerrado.");MaterialObra x=registro(MaterialObra.class,m);alcance(x.obraId,o);q=cantidad(q);List<NecesidadInsumo> prev=em.createQuery("select n from NecesidadInsumo n where n.ticketId=:t and n.materialId=:m",NecesidadInsumo.class).setParameter("t",t).setParameter("m",m).getResultList();if(!prev.isEmpty()){prev.getFirst().cantidad=q;return;}NecesidadInsumo n=new NecesidadInsumo();n.obraId=o;n.ticketId=t;n.materialId=m;n.cantidad=q;em.persist(n);}
    @Transactional public void prepararDemo(String u,Long o){
        rol(u,Rol.PROPIETARIO);Obra obra=core.obtenerObra(u,o);
        if(!obra.getNombre().equals("Residencial Los Robles"))throw new IllegalArgumentException("La carga demostrativa solo está habilitada para Residencial Los Robles.");
        if(!personal(u,o).isEmpty()||!materiales(u,o).isEmpty())throw new IllegalArgumentException("La obra ya tiene personal o materiales. No se sobrescribieron datos.");
        for(Oficio oficio:Oficio.values()){trabajador(u,o,"DEMO / "+oficio.getEtiqueta()+" 1",oficio);}
        material(u,o,"DEMO / Acero de refuerzo","kg","Bodega de prueba");
        material(u,o,"DEMO / Tubería eléctrica","m","Bodega de prueba");
        material(u,o,"DEMO / Pintura","L","Bodega de prueba");
        em.flush();
        for(MaterialObra m:materiales(u,o)){
            movimiento(u,o,m.id,new BigDecimal("20"),false,"Inventario inicial ficticio para demostración");
            for(Ticket t:core.tickets(u,o)){
                if(t.isCancelado()||t.getEstado()==EstadoTicket.COMPLETADO)continue;
                String title=t.getTitulo().toLowerCase(Locale.ROOT);
                if((m.nombre.contains("Acero")&&title.contains("columnas"))||(m.nombre.contains("Tubería")&&title.contains("eléctric"))||(m.nombre.contains("Pintura")&&title.contains("pintura")))necesidad(u,o,t.getId(),m.id,new BigDecimal("50"));
            }
        }
    }
    public List<ModeloRiesgo> modelos(String u){Usuario a=actor(u);if(a.getRol()!=Rol.ADMIN&&a.getRol()!=Rol.PROPIETARIO)throw new AccessDeniedException("No autorizado");return em.createQuery("select m from ModeloRiesgo m order by m.id desc",ModeloRiesgo.class).getResultList();}
    @Transactional public void entrenar(String u,Oficio oficio){rol(u,Rol.PROPIETARIO);String json=motor.ejecutar("train","{\"oficio\":\""+oficio.name()+"\"}",30);ModeloRiesgo m=new ModeloRiesgo();m.oficio=oficio;m.creado=LocalDateTime.now();m.autor=u;m.artefacto=json;m.f1=MotorRiesgo.numero(json,"f1");m.baseline=MotorRiesgo.numero(json,"baselineF1");m.precisionModelo=MotorRiesgo.numero(json,"precision");m.recallModelo=MotorRiesgo.numero(json,"recall");m.dataset=MotorRiesgo.texto(json,"dataset");em.persist(m);}
    @Transactional public void autorizar(String u,Long id,String observaciones){rol(u,Rol.PROPIETARIO);ModeloRiesgo m=registro(ModeloRiesgo.class,id);if(!m.estado.equals("CANDIDATO")||m.f1<=m.baseline)throw new IllegalArgumentException("Solo se autoriza un candidato cuyo F1 supere la línea base.");m.observaciones=CoreReglas.texto(observaciones,500,"Observaciones",true);m.estado="AUTORIZADO";m.autorizador=u;}
    @Transactional public void activar(String u,Long id){rol(u,Rol.ADMIN);ModeloRiesgo m=em.find(ModeloRiesgo.class,id,LockModeType.PESSIMISTIC_WRITE);if(m==null||!m.estado.equals("AUTORIZADO"))throw new IllegalArgumentException("El modelo debe estar autorizado.");em.createQuery("update ModeloRiesgo x set x.estado='HISTORICO' where x.oficio=:o and x.estado='ACTIVO'").setParameter("o",m.oficio).executeUpdate();m.estado="ACTIVO";m.activador=u;}
    public List<AnalisisRiesgo> analisis(String u,Long o){core.obtenerObra(u,o);return lista(AnalisisRiesgo.class,o);}
    @Transactional public void evaluar(String u,Long o,Long id){Ticket t=core.obtenerTicket(u,o,id);AnalisisRiesgo a=new AnalisisRiesgo();a.obraId=o;a.ticketId=id;a.oficio=t.getOficio();a.captura=LocalDateTime.now();a.inicio=t.getInicioPrevisto();a.fin=t.getFinPrevisto();a.duracion=ChronoUnit.DAYS.between(a.inicio,a.fin)+1;a.restantes=ChronoUnit.DAYS.between(a.captura.toLocalDate(),a.fin);a.avance=t.getAvance();a.autor=u;
        a.personal=personal(u,o).stream().filter(x->x.disponible&&x.oficio==a.oficio).count();
        a.material=necesidades(u,o).stream().filter(n->n.ticketId.equals(id)).allMatch(n->registro(MaterialObra.class,n.materialId).saldo.compareTo(n.cantidad)>=0);
        a.dependencias=core.dependencias(u,o,id).stream().filter(d->d.getPrevio().getEstado()!=EstadoTicket.COMPLETADO).count();a.impedimento=core.impedimentos(u,o,id).stream().anyMatch(i->!i.isResuelto());
        a.resultado="NO EVALUABLE";
        if(t.isCancelado()||t.getEstado()==EstadoTicket.COMPLETADO||a.restantes<0){a.explicacion="Ticket cerrado, cancelado o vencido.";}
        else {List<ModeloRiesgo> modelos=em.createQuery("select m from ModeloRiesgo m where m.oficio=:o and m.estado='ACTIVO' order by m.id desc",ModeloRiesgo.class).setParameter("o",a.oficio).setMaxResults(1).getResultList();
            if(modelos.isEmpty())a.explicacion="No existe un modelo activo para el oficio.";
            else {ModeloRiesgo m=modelos.getFirst();a.modeloId=m.id;String x="["+a.duracion+","+a.restantes+","+a.avance.toPlainString()+","+(a.material?1:0)+","+a.personal+","+a.dependencias+","+(a.impedimento?1:0)+"]";
                try{String result=motor.ejecutar("predict","{\"model\":"+m.artefacto+",\"x\":"+x+"}",5);a.resultado=MotorRiesgo.numero(result,"label")==1?"RIESGO DE ATRASO":"SIN RIESGO DETECTADO";a.explicacion=MotorRiesgo.texto(result,"explanation");}catch(IllegalArgumentException e){a.resultado="NO EVALUABLE";a.explicacion=e.getMessage();}
            }
        }em.persist(a);
    }
    @Transactional public void seguimiento(String u,Long o,Long id,String decision,String motivo){core.obtenerObra(u,o);AnalisisRiesgo a=registro(AnalisisRiesgo.class,id);alcance(a.obraId,o);if(!a.resultado.equals("RIESGO DE ATRASO")||a.seguimiento!=null||!Set.of("SEGUIMIENTO","DESCARTADA").contains(decision))throw new IllegalArgumentException("Alerta no disponible para revisión.");a.seguimiento=decision;a.motivo=CoreReglas.texto(motivo,500,"Motivo",true);a.revisor=u;a.revision=LocalDateTime.now();}
}
