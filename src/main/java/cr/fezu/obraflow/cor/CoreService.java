package cr.fezu.obraflow.cor;

import cr.fezu.obraflow.gdu.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import static cr.fezu.obraflow.cor.CoreReglas.*;

@Service @Transactional(readOnly=true)
public class CoreService {
    private final UsuarioRepository usuarios;
    private final ObraRepository obras;
    private final AccesoObraRepository accesos;
    private final EtapaRepository etapas;
    private final TicketRepository tickets;
    private final DependenciaTicketRepository dependencias;
    private final ReporteAvanceRepository reportes;
    private final ImpedimentoRepository impedimentos;
    private final EventoCoreRepository eventos;
    public CoreService(UsuarioRepository usuarios,ObraRepository obras,AccesoObraRepository accesos,EtapaRepository etapas,TicketRepository tickets,DependenciaTicketRepository dependencias,ReporteAvanceRepository reportes,ImpedimentoRepository impedimentos,EventoCoreRepository eventos){
        this.usuarios=usuarios;this.obras=obras;this.accesos=accesos;this.etapas=etapas;this.tickets=tickets;this.dependencias=dependencias;this.reportes=reportes;this.impedimentos=impedimentos;this.eventos=eventos;
    }
    private Usuario actor(String username){
        Usuario u=usuarios.findByUsername(username).orElseThrow(()->new AccessDeniedException("Cuenta no disponible"));
        if(!u.isActivo()||u.isBloqueado()||!(u.getRol()==Rol.PROPIETARIO||u.getRol()==Rol.JEFE_OBRA))throw new AccessDeniedException("No tiene permiso para esta operación");
        return u;
    }
    private void propietario(Usuario u){if(u.getRol()!=Rol.PROPIETARIO)throw new AccessDeniedException("Solo el propietario puede realizar esta operación");}
    public boolean esPropietario(String username){return actor(username).getRol()==Rol.PROPIETARIO;}
    private static ResponseStatusException noEncontrado(){return new ResponseStatusException(HttpStatus.NOT_FOUND,"Registro no encontrado");}
    private Obra obraPermitida(Long id,Usuario u){
        Obra o=obras.findById(id).orElseThrow(CoreService::noEncontrado);
        if(u.getRol()!=Rol.PROPIETARIO&&!accesos.existsByObra_IdAndUsuario_IdAndVigenteTrue(id,u.getId()))throw new AccessDeniedException("No tiene permiso para ver esta obra");
        return o;
    }
    private Ticket ticketPermitido(Long obra,Long id,Usuario u){
        obraPermitida(obra,u);
        Ticket t=tickets.findById(id).orElseThrow(CoreService::noEncontrado);
        if(!t.obra.getId().equals(obra))throw noEncontrado();
        return t;
    }
    private Usuario usuarioActivo(Long id){
        Usuario u=usuarios.findById(id).orElseThrow(()->new IllegalArgumentException("Cuenta no encontrada."));
        if(!u.isActivo()||u.isBloqueado())throw new IllegalArgumentException("La cuenta no está disponible.");
        return u;
    }
    private boolean supervisorValido(Usuario u,Long obra){return u.isActivo()&&!u.isBloqueado()&&(u.getRol()==Rol.PROPIETARIO||(u.getRol()==Rol.JEFE_OBRA&&accesos.existsByObra_IdAndUsuario_IdAndVigenteTrue(obra,u.getId())));}
    private Usuario supervisor(Long id,Long obra){Usuario u=usuarioActivo(id);if(!supervisorValido(u,obra))throw new IllegalArgumentException("Seleccione un responsable autorizado en la obra.");return u;}
    private void evento(Obra o,Ticket t,Usuario u,String accion,String detalle){
        EventoCore e=new EventoCore();e.obra=o;e.ticket=t;e.autor=u;e.accion=accion;e.detalle=detalle;e.momento=LocalDateTime.now();eventos.save(e);
    }
    private void editable(Ticket t){if(t.cancelado||t.estado==EstadoTicket.COMPLETADO)throw new IllegalArgumentException("El ticket ya no admite cambios.");}
    public List<Obra> listar(String username,String buscar){
        Usuario u=actor(username);
        String q=buscar==null?"":buscar.strip().toLowerCase(Locale.ROOT);
        List<Obra> lista=u.getRol()==Rol.PROPIETARIO?obras.findAllByOrderByIdDesc():accesos.findByUsuario_IdAndVigenteTrue(u.getId()).stream().map(a->a.obra).toList();
        return lista.stream().filter(o->q.isEmpty()||(o.nombre+" "+o.ubicacion+" "+o.cliente.getNombre()+" "+o.id).toLowerCase(Locale.ROOT).contains(q)).toList();
    }
    public List<Usuario> clientes(String username){propietario(actor(username));return usuarios.findAllByOrderByUsernameAsc().stream().filter(u->u.getRol()==Rol.CLIENTE&&u.isActivo()&&!u.isBloqueado()).toList();}
    @Transactional
    public void crearObra(String username,String nombre,String ubicacion,String descripcion,LocalDate inicio,LocalDate fin,Long cliente){
        Usuario u=actor(username);propietario(u);fechas(inicio,fin);
        Usuario c=usuarioActivo(cliente);if(c.getRol()!=Rol.CLIENTE)throw new IllegalArgumentException("Seleccione un cliente activo.");
        Obra o=new Obra();o.nombre=texto(nombre,100,"Nombre",true);o.ubicacion=texto(ubicacion,200,"Ubicación",true);o.descripcion=texto(descripcion,1000,"Descripción",true);o.inicioPrevisto=inicio;o.finPrevisto=fin;o.cliente=c;obras.saveAndFlush(o);
        AccesoObra a=new AccesoObra();a.obra=o;a.usuario=c;accesos.save(a);evento(o,null,u,"CREAR_OBRA",o.nombre);evento(o,null,u,"AUTORIZAR_CLIENTE",c.getUsername());
    }
    public Obra obtenerObra(String username,Long id){return obraPermitida(id,actor(username));}
    public List<Etapa> etapas(String username,Long id){obraPermitida(id,actor(username));return etapas.findByObra_IdOrderByOrdenAsc(id);}
    public List<Ticket> tickets(String username,Long id){obraPermitida(id,actor(username));return tickets.findByObra_IdOrderByIdDesc(id);}
    public List<AccesoObra> accesos(String username,Long id){Usuario u=actor(username);propietario(u);obraPermitida(id,u);return accesos.findByObra_IdOrderByIdAsc(id);}
    public List<Usuario> candidatosAcceso(String username){propietario(actor(username));return usuarios.findAllByOrderByUsernameAsc().stream().filter(u->u.isActivo()&&!u.isBloqueado()&&(u.getRol()==Rol.JEFE_OBRA||u.getRol()==Rol.OBRERO||u.getRol()==Rol.CLIENTE)).toList();}
    public List<Usuario> supervisores(String username,Long id){obraPermitida(id,actor(username));return usuarios.findAllByOrderByUsernameAsc().stream().filter(u->supervisorValido(u,id)).toList();}
    @Transactional
    public void asignarAcceso(String username,Long id,Long usuario,boolean publicar){
        Usuario u=actor(username);propietario(u);Obra o=obraPermitida(id,u);Usuario nuevo=usuarioActivo(usuario);
        if(nuevo.getRol()==Rol.ADMIN||nuevo.getRol()==Rol.PROPIETARIO)throw new IllegalArgumentException("Rol no elegible para asignación.");
        if(nuevo.getRol()==Rol.CLIENTE&&!nuevo.getId().equals(o.cliente.getId()))throw new IllegalArgumentException("Solo se autoriza al cliente registrado de esta obra.");
        AccesoObra a=accesos.findByObra_IdAndUsuario_Id(id,usuario).orElseGet(AccesoObra::new);a.obra=o;a.usuario=nuevo;a.vigente=true;a.puedePublicar=nuevo.getRol()==Rol.JEFE_OBRA&&publicar;accesos.save(a);evento(o,null,u,"ASIGNAR_ACCESO",nuevo.getUsername());
    }
    @Transactional
    public void retirarAcceso(String username,Long id,Long usuario,String motivo){
        Usuario u=actor(username);propietario(u);Obra o=obraPermitida(id,u);String m=texto(motivo,200,"Motivo",true);
        AccesoObra a=accesos.findByObra_IdAndUsuario_Id(id,usuario).orElseThrow(()->new IllegalArgumentException("Acceso no encontrado."));
        if(!a.vigente)throw new IllegalArgumentException("El acceso ya fue retirado.");
        if(tickets.findByObra_IdOrderByIdDesc(id).stream().anyMatch(t->!t.cancelado&&t.estado!=EstadoTicket.COMPLETADO&&t.responsable.getId().equals(usuario)))throw new IllegalArgumentException("Reasigne primero los tickets abiertos de este responsable.");
        a.vigente=false;a.puedePublicar=false;evento(o,null,u,"RETIRAR_ACCESO",a.usuario.getUsername()+": "+m);
    }
    @Transactional
    public void editarTicket(String username,Long obra,Long id,Long version,String titulo,String descripcion,String ubicacion,String criterios){
        Usuario u=actor(username);Ticket t=ticketPermitido(obra,id,u);editable(t);estado(t.estado,EstadoTicket.PENDIENTE);
        if(!Objects.equals(t.version,version))throw new IllegalArgumentException("El ticket cambió. Recargue antes de guardar.");
        String a=texto(titulo,100,"Título",true),b=texto(descripcion,1000,"Descripción",true),c=texto(ubicacion,200,"Ubicación",true),d=texto(criterios,1000,"Criterios",true);
        if(a.equals(t.titulo)&&b.equals(t.descripcion)&&c.equals(t.ubicacion)&&d.equals(t.criterios))throw new IllegalArgumentException("No se realizaron cambios.");
        String anterior=t.titulo+" | "+t.descripcion+" | "+t.ubicacion+" | "+t.criterios;
        String nuevo=a+" | "+b+" | "+c+" | "+d;
        t.titulo=a;t.descripcion=b;t.ubicacion=c;t.criterios=d;
        // Split audit payload to respect existing 1500-character column.
        for(int i=0;i<anterior.length();i+=1200)evento(t.obra,t,u,"EDITAR_TICKET_ANTES",anterior.substring(i,Math.min(i+1200,anterior.length())));
        for(int i=0;i<nuevo.length();i+=1200)evento(t.obra,t,u,"EDITAR_TICKET_DESPUES",nuevo.substring(i,Math.min(i+1200,nuevo.length())));
    }
    @Transactional
    public void priorizar(String username,Long obra,Long id,Prioridad prioridad,String motivo){Usuario u=actor(username);Ticket t=ticketPermitido(obra,id,u);editable(t);estado(t.estado,EstadoTicket.PENDIENTE);String m=texto(motivo,200,"Motivo",true);if(prioridad==null||prioridad==t.prioridad)throw new IllegalArgumentException("Seleccione una prioridad distinta.");String antes=t.prioridad.name();t.prioridad=prioridad;evento(t.obra,t,u,"PRIORIZAR",antes+" → "+prioridad.name()+": "+m);}
    @Transactional
    public void crearEtapa(String username,Long id,String nombre,String descripcion,int orden){
        Usuario u=actor(username);Obra o=obraPermitida(id,u);
        if(orden<=0||etapas.existsByObra_IdAndOrden(id,orden))throw new IllegalArgumentException("El orden debe ser positivo y único en la obra.");
        Etapa e=new Etapa();e.obra=o;e.nombre=texto(nombre,100,"Nombre",true);e.descripcion=texto(descripcion,200,"Descripción",false);e.orden=orden;etapas.save(e);evento(o,null,u,"CREAR_ETAPA",e.nombre);
    }
    @Transactional
    public void crearTicket(String username,Long id,Long etapa,Long responsable,String titulo,String descripcion,String ubicacion,String criterios,LocalDate inicio,LocalDate fin,Prioridad prioridad,Oficio oficio){
        Usuario u=actor(username);Obra o=obraPermitida(id,u);fechas(inicio,fin);
        if(inicio.isBefore(o.inicioPrevisto)||fin.isAfter(o.finPrevisto))throw new IllegalArgumentException("Las fechas del ticket deben estar dentro de las fechas de la obra.");
        Etapa e=etapas.findById(etapa).orElseThrow(CoreService::noEncontrado);if(!e.obra.getId().equals(id))throw new IllegalArgumentException("La etapa no pertenece a esta obra.");
        Ticket t=new Ticket();t.obra=o;t.etapa=e;t.responsable=supervisor(responsable,id);t.titulo=texto(titulo,100,"Título",true);t.descripcion=texto(descripcion,1000,"Descripción",true);t.ubicacion=texto(ubicacion,200,"Ubicación",true);t.criterios=texto(criterios,1000,"Criterios",true);t.inicioPrevisto=inicio;t.finPrevisto=fin;t.prioridad=Objects.requireNonNull(prioridad);t.oficio=Objects.requireNonNull(oficio);tickets.saveAndFlush(t);evento(o,t,u,"CREAR_TICKET",t.getCodigo()+" "+t.titulo);
    }
    public List<Ticket> subtareas(String username,Long obra,Long id){
        ticketPermitido(obra,id,actor(username));return tickets.findByPadre_IdOrderByIdAsc(id);
    }
    @Transactional
    public void crearSubtarea(String username,Long obra,Long id,Long responsable,String titulo,String descripcion,String criterios,LocalDate inicio,LocalDate fin){
        Usuario u=actor(username);Ticket p=ticketPermitido(obra,id,u);editable(p);estado(p.estado,EstadoTicket.PENDIENTE,EstadoTicket.EN_PROCESO,EstadoTicket.BLOQUEADO);
        fechas(inicio,fin);if(inicio.isBefore(p.inicioPrevisto)||fin.isAfter(p.finPrevisto))throw new IllegalArgumentException("Las fechas deben estar dentro del período del ticket padre.");
        String nombre=texto(titulo,100,"Título",true);
        if(tickets.findByPadre_IdOrderByIdAsc(id).stream().anyMatch(x->x.titulo.equalsIgnoreCase(nombre)))throw new IllegalArgumentException("Ya existe una subtarea con ese título.");
        Ticket t=new Ticket();t.padre=p;t.obra=p.obra;t.etapa=p.etapa;t.responsable=supervisor(responsable,obra);t.titulo=nombre;t.descripcion=texto(descripcion,1000,"Descripción",true);t.ubicacion=p.ubicacion;t.criterios=texto(criterios,1000,"Criterios",true);t.inicioPrevisto=inicio;t.finPrevisto=fin;t.prioridad=p.prioridad;t.oficio=p.oficio;
        tickets.saveAndFlush(t);evento(t.obra,p,u,"CREAR_SUBTAREA",t.getCodigo()+" "+t.titulo);evento(t.obra,t,u,"CREAR_TICKET","Subtarea de "+p.getCodigo());
    }
    private void verificarSubtareas(Long id){
        if(tickets.findByPadre_IdOrderByIdAsc(id).stream().anyMatch(x->x.cancelado||x.estado!=EstadoTicket.COMPLETADO))throw new IllegalArgumentException("Complete y acepte las subtareas antes de cerrar el ticket padre.");
    }
    public Ticket obtenerTicket(String username,Long obra,Long id){return ticketPermitido(obra,id,actor(username));}
    public List<DependenciaTicket> dependencias(String username,Long obra,Long id){ticketPermitido(obra,id,actor(username));return dependencias.findByTicket_Id(id);}
    public List<ReporteAvance> reportes(String username,Long obra,Long id){ticketPermitido(obra,id,actor(username));return reportes.findByTicket_IdOrderByIdDesc(id);}
    public List<Impedimento> impedimentos(String username,Long obra,Long id){ticketPermitido(obra,id,actor(username));return impedimentos.findByTicket_IdOrderByIdAsc(id);}
    public List<EventoCore> historial(String username,Long obra,Long id){ticketPermitido(obra,id,actor(username));return eventos.findByTicket_IdOrderByIdDesc(id);}
    private boolean alcanza(Long desde,Long objetivo,Set<Long> vistos){
        if(desde.equals(objetivo))return true;if(!vistos.add(desde))return false;
        return dependencias.findByTicket_Id(desde).stream().anyMatch(d->alcanza(d.previo.getId(),objetivo,vistos));
    }
    @Transactional
    public void agregarDependencia(String username,Long obra,Long id,Long previo){
        Usuario u=actor(username);Ticket t=ticketPermitido(obra,id,u);Ticket p=ticketPermitido(obra,previo,u);editable(t);estado(t.estado,EstadoTicket.PENDIENTE);
        if(p.cancelado||dependencias.existsByTicket_IdAndPrevio_Id(id,previo)||alcanza(previo,id,new HashSet<>()))throw new IllegalArgumentException("Dependencia inválida, duplicada o circular.");
        DependenciaTicket d=new DependenciaTicket();d.ticket=t;d.previo=p;dependencias.save(d);evento(t.obra,t,u,"DEPENDENCIA",p.getCodigo());
    }
    @Transactional
    public void iniciar(String username,Long obra,Long id){
        Usuario u=actor(username);Ticket t=ticketPermitido(obra,id,u);editable(t);estado(t.estado,EstadoTicket.PENDIENTE);
        if(dependencias.findByTicket_Id(id).stream().anyMatch(d->d.previo.estado!=EstadoTicket.COMPLETADO||d.previo.cancelado))throw new IllegalArgumentException("Complete las dependencias antes de iniciar.");
        t.estado=EstadoTicket.EN_PROCESO;t.inicioReal=LocalDateTime.now();t.obra.estado=EstadoObra.EJECUCION;evento(t.obra,t,u,"INICIAR","Trabajo iniciado");
    }
    @Transactional
    public void responsable(String username,Long obra,Long id,Long responsable,String motivo){
        Usuario u=actor(username);Ticket t=ticketPermitido(obra,id,u);editable(t);Usuario nuevo=supervisor(responsable,obra);String razon=texto(motivo,200,"Motivo",true);
        if(t.responsable.getId().equals(nuevo.getId()))throw new IllegalArgumentException("No se realizaron cambios.");
        String anterior=t.responsable.getUsername();t.responsable=nuevo;evento(t.obra,t,u,"CAMBIO_RESPONSABLE",anterior+" → "+nuevo.getUsername()+": "+razon);
    }
    @Transactional
    public void avance(String username,Long obra,Long id,LocalDate fecha,BigDecimal realizado,String descripcion){
        Usuario u=actor(username);Ticket t=ticketPermitido(obra,id,u);editable(t);estado(t.estado,EstadoTicket.EN_PROCESO,EstadoTicket.BLOQUEADO);
        if(fecha==null||fecha.isAfter(LocalDate.now())||t.inicioReal==null||fecha.isBefore(t.inicioReal.toLocalDate()))throw new IllegalArgumentException("La fecha del avance debe estar entre el inicio real y hoy.");
        ReporteAvance r=new ReporteAvance();r.ticket=t;r.autor=u;r.fecha=fecha;r.registrado=LocalDateTime.now();r.porcentaje=porcentaje(realizado);r.descripcion=texto(descripcion,1000,"Descripción",true);reportes.save(r);t.avance=r.porcentaje;evento(t.obra,t,u,"REGISTRAR_AVANCE",r.porcentaje+"%: "+r.descripcion);
    }
    @Transactional
    public void bloquear(String username,Long obra,Long id,CausaImpedimento causa,Long responsable,String descripcion){
        Usuario u=actor(username);Ticket t=ticketPermitido(obra,id,u);editable(t);estado(t.estado,EstadoTicket.EN_PROCESO,EstadoTicket.PENDIENTE,EstadoTicket.BLOQUEADO);
        Impedimento i=new Impedimento();i.ticket=t;i.causa=Objects.requireNonNull(causa);i.responsable=supervisor(responsable,obra);i.descripcion=texto(descripcion,1000,"Descripción",true);i.apertura=LocalDateTime.now();
        i.estadoAnterior=t.estado==EstadoTicket.BLOQUEADO?impedimentos.findByTicket_IdOrderByIdAsc(id).stream().filter(x->!x.resuelto).findFirst().orElseThrow().estadoAnterior:t.estado;
        impedimentos.save(i);t.estado=EstadoTicket.BLOQUEADO;evento(t.obra,t,u,"IMPEDIMENTO",i.causa.getEtiqueta()+": "+i.descripcion);
    }
    @Transactional
    public void resolver(String username,Long obra,Long id,Long impedimento,String solucion){
        Usuario u=actor(username);Ticket t=ticketPermitido(obra,id,u);editable(t);estado(t.estado,EstadoTicket.BLOQUEADO);
        Impedimento i=impedimentos.findById(impedimento).orElseThrow(CoreService::noEncontrado);if(!i.ticket.getId().equals(id)||i.resuelto)throw new IllegalArgumentException("Impedimento no disponible.");
        i.solucion=texto(solucion,1000,"Solución",true);i.resuelto=true;i.resolutor=u;i.cierre=LocalDateTime.now();impedimentos.flush();
        if(!impedimentos.existsByTicket_IdAndResueltoFalse(id))t.estado=i.estadoAnterior;
        evento(t.obra,t,u,"RESOLVER_IMPEDIMENTO",i.solucion);
    }
    @Transactional
    public void solicitarRevision(String username,Long obra,Long id,LocalDate fin,Long reporte,String resumen){
        Usuario u=actor(username);Ticket t=ticketPermitido(obra,id,u);editable(t);estado(t.estado,EstadoTicket.EN_PROCESO);verificarSubtareas(id);
        ReporteAvance r=reportes.findById(reporte).orElseThrow(CoreService::noEncontrado);
        if(!r.ticket.getId().equals(id)||r.porcentaje.compareTo(new BigDecimal("100"))!=0||t.avance.compareTo(new BigDecimal("100"))!=0||!r.estado.equals("PENDIENTE_REVISION"))throw new IllegalArgumentException("Seleccione un reporte pendiente del 100% y actualice el avance a 100%.");
        if(fin==null||t.inicioReal==null||fin.isBefore(t.inicioReal.toLocalDate())||fin.isAfter(LocalDate.now()))throw new IllegalArgumentException("Fecha real de terminación inválida.");
        if(impedimentos.existsByTicket_IdAndResueltoFalse(id))throw new IllegalArgumentException("Resuelva los impedimentos abiertos.");
        String nota=texto(resumen,1000,"Resumen",true);t.finRealDeclarado=fin;t.momentoSolicitud=LocalDateTime.now();t.reporteRevisionId=reporte;t.estado=EstadoTicket.PENDIENTE_REVISION;evento(t.obra,t,u,"SOLICITAR_REVISION",nota);
    }
    @Transactional
    public void aceptar(String username,Long obra,Long id,List<Integer> criterios,String descripcion){
        Usuario u=actor(username);Ticket t=ticketPermitido(obra,id,u);editable(t);estado(t.estado,EstadoTicket.PENDIENTE_REVISION);verificarSubtareas(id);criteriosCompletos(t.getCriteriosLista().size(),criterios);String nota=texto(descripcion,1000,"Actualización",true);
        ReporteAvance r=reportes.findById(t.reporteRevisionId).orElseThrow(CoreService::noEncontrado);r.estado="ACEPTADO";t.finRealVerificado=t.finRealDeclarado;t.estado=EstadoTicket.COMPLETADO;evento(t.obra,t,u,"ACEPTAR_TRABAJO",nota);
    }
    @Transactional
    public void corregir(String username,Long obra,Long id,List<Integer> incumplidos,String observaciones){
        Usuario u=actor(username);Ticket t=ticketPermitido(obra,id,u);editable(t);estado(t.estado,EstadoTicket.PENDIENTE_REVISION);List<String> lista=t.getCriteriosLista();
        if(incumplidos==null||incumplidos.isEmpty()||incumplidos.stream().anyMatch(n->n<0||n>=lista.size()))throw new IllegalArgumentException("Seleccione los criterios incumplidos.");
        String nota=texto(observaciones,1000,"Observaciones",true);ReporteAvance r=reportes.findById(t.reporteRevisionId).orElseThrow(CoreService::noEncontrado);r.estado="DEVUELTO";t.estado=EstadoTicket.EN_PROCESO;t.reporteRevisionId=null;t.finRealDeclarado=null;evento(t.obra,t,u,"SOLICITAR_CORRECCION",nota+" | Criterios: "+incumplidos);
    }
}
