package cr.fezu.obraflow.gdu;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
@Service @Transactional(readOnly=true)
public class GestionCuentaService {
 private final UsuarioRepository repo; private final PasswordEncoder encoder; private final UsuarioService registro;
 @PersistenceContext EntityManager em;
 public GestionCuentaService(UsuarioRepository repo,PasswordEncoder encoder,UsuarioService registro){this.repo=repo;this.encoder=encoder;this.registro=registro;}
 private Usuario actor(String u){return repo.findByUsername(u).filter(x->x.isActivo()&&!x.isBloqueado()).orElseThrow(()->new AccessDeniedException("Cuenta no disponible"));}
 private Usuario gestor(String u){Usuario a=actor(u);if(a.getRol()!=Rol.ADMIN&&a.getRol()!=Rol.PROPIETARIO)throw new AccessDeniedException("Sin autorización");return a;}
 private static void exigir(boolean ok,String m){if(!ok)throw new IllegalArgumentException(m);}
 private static String texto(String s,int n){s=s==null?"":s.strip();exigir(!s.isEmpty()&&s.length()<=n,"Complete el campo obligatorio (máximo "+n+").");return s;}
 private Usuario objetivo(String u,Long id,boolean cambio){Usuario a=gestor(u);Usuario x=repo.findById(id).orElseThrow(()->new IllegalArgumentException("Cuenta no encontrada"));if(a.getRol()==Rol.PROPIETARIO&&x.getRol()==Rol.ADMIN)throw new AccessDeniedException("Cuenta protegida");if(cambio&&(x.getId().equals(a.getId())||x.getRol()==Rol.ADMIN||x.getRol()==Rol.PROPIETARIO))throw new IllegalArgumentException("Cuenta protegida. No se permite esta operación.");return x;}
 private void evento(String u,Long id,String accion,String detalle){EventoUsuario e=new EventoUsuario();e.usuarioId=id;e.autor=u;e.accion=accion;e.detalle=detalle;e.momento=LocalDateTime.now(ZoneId.of("America/Costa_Rica"));em.persist(e);}
 public List<Usuario> listar(String u,String q,String rol,String estado){Usuario a=gestor(u);String b=q.strip().toLowerCase(Locale.ROOT);return repo.findAllByOrderByUsernameAsc().stream().filter(x->a.getRol()==Rol.ADMIN||x.getRol()!=Rol.ADMIN).filter(x->(x.getUsername()+" "+x.getNombre()+" "+x.getId()).toLowerCase(Locale.ROOT).contains(b)).filter(x->rol.isBlank()||x.getRol().name().equals(rol)).filter(x->estado.isBlank()||switch(estado){case "ACTIVO"->x.isActivo()&&!x.isBloqueado();case "INACTIVO"->!x.isActivo();case "BLOQUEADO"->x.isBloqueado();default->false;}).toList();}
 public Usuario detalle(String u,Long id){return objetivo(u,id,false);}
 public List<EventoUsuario> historial(String u,Long id){objetivo(u,id,false);return em.createQuery("select e from EventoUsuario e where e.usuarioId=:id order by e.id desc",EventoUsuario.class).setParameter("id",id).getResultList();}
 public record Vinculo(Long id,String nombre,boolean vigente){}
 public List<Vinculo> obras(String u,Long id){objetivo(u,id,false);return em.createQuery("select a.obra.id,a.obra.nombre,a.vigente from AccesoObra a where a.usuario.id=:id",Object[].class).setParameter("id",id).getResultList().stream().map(x->new Vinculo((Long)x[0],(String)x[1],(Boolean)x[2])).toList();}
 @Transactional public void crear(String u,String username,String nombre,String password,Rol rol){Usuario a=gestor(u);exigir(rol!=null&&rol!=Rol.ADMIN&&(rol!=Rol.PROPIETARIO||a.getRol()==Rol.ADMIN),"Rol protegido.");registro.registrar(username,nombre,password,rol);Usuario x=repo.findByUsername(UsuarioService.normalizar(username)).orElseThrow();evento(u,x.getId(),"REGISTRAR",x.getRol().name());}
 @Transactional public void cambiar(String u,Long id,String accion,String valor){Usuario x=objetivo(u,id,true);String v=texto(valor,accion.equals("NOMBRE")?120:200);switch(accion){case "NOMBRE"->{exigir(!x.getNombre().equals(v),"No se realizaron cambios.");String anterior=x.getNombre();x.nombre(v);evento(u,id,accion,anterior+" → "+v);}case "BAJA","REACTIVAR"->{boolean nuevo=accion.equals("REACTIVAR");exigir(x.isActivo()!=nuevo,"Estado ya registrado.");x.actividad(nuevo,v);evento(u,id,accion,v);}case "BLOQUEAR","DESBLOQUEAR"->{boolean nuevo=accion.equals("BLOQUEAR");exigir(x.isBloqueado()!=nuevo,"Estado ya registrado.");x.bloqueo(nuevo,v);evento(u,id,accion,v);}default->throw new IllegalArgumentException("Operación inválida.");}}
 @Transactional public void propia(String u,String anterior,String nueva,String confirmacion){Usuario x=actor(u);exigir(encoder.matches(anterior,x.passwordHash()),"La contraseña actual no coincide.");exigir(nueva!=null&&nueva.length()>=12&&nueva.length()<=128,"La nueva contraseña debe tener de 12 a 128 caracteres.");exigir(nueva.equals(confirmacion),"Las contraseñas no coinciden.");exigir(!encoder.matches(nueva,x.passwordHash()),"La nueva contraseña debe ser diferente.");x.clave(encoder.encode(nueva));evento(u,x.getId(),"CAMBIAR_CLAVE","Cambio por titular; sin datos secretos");}
}
