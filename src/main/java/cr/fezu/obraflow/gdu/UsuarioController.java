package cr.fezu.obraflow.gdu;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import java.util.Arrays;
@Controller
public class UsuarioController {
 private final GestionCuentaService service;
 public UsuarioController(GestionCuentaService service){this.service=service;}
 @GetMapping("/usuarios") public String usuarios(Authentication a,Model m,@RequestParam(defaultValue="") String q,@RequestParam(defaultValue="") String rol,@RequestParam(defaultValue="") String estado){m.addAttribute("usuarios",service.listar(a.getName(),q,rol,estado));m.addAttribute("roles",Rol.values());m.addAttribute("rolesAlta",Arrays.stream(Rol.values()).filter(r->r!=Rol.ADMIN&&(r!=Rol.PROPIETARIO||a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_ADMIN")))).toList());m.addAttribute("q",q);m.addAttribute("rolFiltro",rol);m.addAttribute("estadoFiltro",estado);return "usuarios";}
 @PostMapping("/usuarios") public String crear(Authentication a,@RequestParam String username,@RequestParam String nombre,@RequestParam String password,@RequestParam Rol rol,RedirectAttributes f){try{service.crear(a.getName(),username,nombre,password,rol);f.addFlashAttribute("exito","Usuario registrado correctamente.");}catch(IllegalArgumentException e){f.addFlashAttribute("error",e.getMessage());}catch(DataIntegrityViolationException e){f.addFlashAttribute("error","No se pudo registrar. Revise si el usuario ya existe.");}return "redirect:/usuarios";}
 @GetMapping("/usuarios/{id}") public String detalle(Authentication a,Model m,@PathVariable Long id){Usuario x=service.detalle(a.getName(),id);m.addAttribute("cuenta",x);m.addAttribute("vinculos",service.obras(a.getName(),id));m.addAttribute("eventos",service.historial(a.getName(),id));m.addAttribute("editable",x.getRol()!=Rol.ADMIN&&x.getRol()!=Rol.PROPIETARIO&&!x.getUsername().equals(a.getName()));return "cuenta-detalle";}
 @PostMapping("/usuarios/{id}/cambio") public String cambiar(Authentication a,@PathVariable Long id,@RequestParam String accion,@RequestParam String valor,RedirectAttributes f){try{service.cambiar(a.getName(),id,accion,valor);f.addFlashAttribute("exito","Cuenta actualizada correctamente.");}catch(IllegalArgumentException e){f.addFlashAttribute("error",e.getMessage());}return "redirect:/usuarios/"+id;}
 @GetMapping("/mi-cuenta") public String propia(){return "mi-cuenta";}
 @PostMapping("/mi-cuenta") public String propia(Authentication a,@RequestParam String anterior,@RequestParam String nueva,@RequestParam String confirmacion,RedirectAttributes f,HttpServletRequest req,jakarta.servlet.http.HttpServletResponse resp){try{service.propia(a.getName(),anterior,nueva,confirmacion);new SecurityContextLogoutHandler().logout(req,resp,a);return "redirect:/login?logout";}catch(IllegalArgumentException e){f.addFlashAttribute("error",e.getMessage());return "redirect:/mi-cuenta";}}
}
