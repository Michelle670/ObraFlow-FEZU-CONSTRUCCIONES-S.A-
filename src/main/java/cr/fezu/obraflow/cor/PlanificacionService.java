package cr.fezu.obraflow.cor;
import jakarta.persistence.*;
import cr.fezu.obraflow.gdu.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import java.time.*;
import java.util.*;
@Service @Transactional(readOnly=true)
public class PlanificacionService {
 private final CoreService core;private final UsuarioRepository usuarios;
 @PersistenceContext EntityManager em;
 public PlanificacionService(CoreService core,UsuarioRepository usuarios){this.core=core;this.usuarios=usuarios;}
 public record Hito(Long id,String nombre,LocalDate fecha,String etapa,boolean cumplido,long total,long listos,String codigos){}
 private List<HitoObra> datos(Long o){return em.createQuery("select h from HitoObra h where h.obraId=:o order by h.fecha,h.id",HitoObra.class).setParameter("o",o).getResultList();}
 public List<Hito> listar(String u,Long o){
  core.obtenerObra(u,o);
  Map<Long,Ticket> ts=new HashMap<>();core.tickets(u,o).forEach(t->ts.put(t.id,t));
  Map<Long,String> es=new HashMap<>();core.etapas(u,o).forEach(e->es.put(e.id,e.nombre));
  return datos(o).stream().map(h->new Hito(h.id,h.nombre,h.fecha,es.getOrDefault(h.etapaId,"Etapa"),h.cumplido,h.requeridos.size(),h.requeridos.stream().map(ts::get).filter(t->t!=null&&!t.cancelado&&t.estado==EstadoTicket.COMPLETADO).count(),h.requeridos.stream().sorted().map(x->"T"+x).reduce((a,b)->a+", "+b).orElse(""))).toList();
 }
 private void evento(String u,Long o,String accion,String detalle){EventoCore e=new EventoCore();e.obra=em.getReference(Obra.class,o);e.autor=usuarios.findByUsername(u).orElseThrow();e.accion=accion;e.detalle=detalle;e.momento=LocalDateTime.now(ZoneId.of("America/Costa_Rica"));em.persist(e);}
 @Transactional public void crear(String u,Long o,Long etapa,String nombre,LocalDate fecha,List<Long> requeridos){
  Obra obra=core.obtenerObra(u,o);em.find(Obra.class,o,LockModeType.PESSIMISTIC_WRITE);
  String n=CoreReglas.texto(nombre,100,"Nombre",true);
  if(fecha==null||fecha.isBefore(obra.inicioPrevisto)||fecha.isAfter(obra.finPrevisto))throw new IllegalArgumentException("La fecha debe estar dentro de la obra.");
  if(core.etapas(u,o).stream().noneMatch(e->e.id.equals(etapa)))throw new IllegalArgumentException("Seleccione una etapa de esta obra.");
  if(requeridos==null||requeridos.isEmpty())throw new IllegalArgumentException("Seleccione los tickets requeridos.");
  Set<Long> ids=new LinkedHashSet<>(requeridos);
  Map<Long,Ticket> ts=new HashMap<>();core.tickets(u,o).forEach(t->ts.put(t.id,t));
  if(ids.stream().anyMatch(id->!ts.containsKey(id)||ts.get(id).cancelado||!ts.get(id).etapa.id.equals(etapa)))throw new IllegalArgumentException("Todos los tickets deben pertenecer a la etapa seleccionada.");
  if(datos(o).stream().anyMatch(h->h.etapaId.equals(etapa)&&h.nombre.equalsIgnoreCase(n)))throw new IllegalArgumentException("Ya existe un hito con ese nombre en la etapa.");
  HitoObra h=new HitoObra();h.obraId=o;h.etapaId=etapa;h.nombre=n;h.fecha=fecha;h.requeridos.addAll(ids);h.autor=u;h.registro=LocalDateTime.now(ZoneId.of("America/Costa_Rica"));em.persist(h);evento(u,o,"COR_HITO",n);
 }
 @Transactional public void cumplir(String u,Long o,Long id){
  core.obtenerObra(u,o);HitoObra h=em.find(HitoObra.class,id,LockModeType.PESSIMISTIC_WRITE);if(h==null||!h.obraId.equals(o))throw new AccessDeniedException("Hito no disponible");
  if(h.cumplido)throw new IllegalArgumentException("El hito ya fue confirmado.");
  Map<Long,Ticket> ts=new HashMap<>();core.tickets(u,o).forEach(t->ts.put(t.id,t));
  if(h.requeridos.isEmpty()||h.requeridos.stream().anyMatch(x->!ts.containsKey(x)||ts.get(x).cancelado||ts.get(x).estado!=EstadoTicket.COMPLETADO))throw new IllegalArgumentException("Complete los tickets requeridos antes de confirmar el hito.");
  h.cumplido=true;evento(u,o,"COR_HITO_CUMPLIDO",h.nombre);
 }
 @Transactional public void demo(String u,Long o){
  Obra b=core.obtenerObra(u,o);if(!"Residencial Los Robles".equals(b.nombre))throw new IllegalArgumentException("Solo obra de demostración.");
  em.find(Obra.class,o,LockModeType.PESSIMISTIC_WRITE);
  List<Ticket> ts=core.tickets(u,o).stream().filter(t->!t.cancelado).toList();
  for(Etapa e:core.etapas(u,o)){List<Ticket> grupo=ts.stream().filter(t->t.etapa.id.equals(e.id)).toList();if(grupo.isEmpty())continue;
   String n="DEMO / "+e.nombre; if(datos(o).stream().anyMatch(h->h.etapaId.equals(e.id)&&h.nombre.equalsIgnoreCase(n)))continue;
   crear(u,o,e.id,n,grupo.stream().map(t->t.finPrevisto).max(LocalDate::compareTo).orElseThrow(),grupo.stream().map(t->t.id).toList());
  }
 }
}
