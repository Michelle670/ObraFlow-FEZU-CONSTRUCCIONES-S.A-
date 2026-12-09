package cr.fezu.obraflow.cor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.util.*;
@Controller
public class ComplementosController {
    private final CoreService core; private final ComplementosService s;
    public ComplementosController(CoreService core,ComplementosService s){this.core=core;this.s=s;}
    private String ejecutar(Runnable r,RedirectAttributes f,String destino){try{r.run();f.addFlashAttribute("exito","Operación guardada correctamente.");}catch(IllegalArgumentException e){f.addFlashAttribute("error",e.getMessage());}return "redirect:"+destino;}
    private String u(Authentication a){return a.getName();}
    @GetMapping({"/tickets","/kanban","/personal","/materiales","/riesgos"}) public String selector(Authentication a,Model m,jakarta.servlet.http.HttpServletRequest req){m.addAttribute("usuario",u(a));m.addAttribute("obras",core.listar(u(a),""));String modulo=req.getServletPath().substring(1);m.addAttribute("modulo",modulo);return "cor/selector";}
    @GetMapping("/obras/{o}/gestion-tickets") public String tickets(Authentication a,Model m,@PathVariable Long o){m.addAttribute("usuario",u(a));m.addAttribute("obra",core.obtenerObra(u(a),o));m.addAttribute("tickets",core.tickets(u(a),o));return "cor/tickets-lista";}
    @GetMapping("/obras/{o}/personal") public String personal(Authentication a,Model m,@PathVariable Long o){base(a,m,o);m.addAttribute("personal",s.personal(u(a),o));return "cor/personal";}
    @GetMapping("/obras/{o}/materiales") public String materiales(Authentication a,Model m,@PathVariable Long o){base(a,m,o);m.addAttribute("materiales",s.materiales(u(a),o));m.addAttribute("movimientos",s.movimientos(u(a),o));m.addAttribute("necesidades",s.necesidades(u(a),o));return "cor/materiales";}
    @GetMapping("/obras/{o}/riesgos") public String riesgos(Authentication a,Model m,@PathVariable Long o){base(a,m,o);m.addAttribute("analisis",s.analisis(u(a),o));m.addAttribute("propietario",core.esPropietario(u(a)));return "cor/riesgos";}
    private void base(Authentication a,Model m,Long o){m.addAttribute("usuario",u(a));m.addAttribute("obra",core.obtenerObra(u(a),o));m.addAttribute("oficios",Oficio.values());m.addAttribute("tickets",core.tickets(u(a),o));}
    @PostMapping("/obras/{o}/personal") public String trabajador(Authentication a,RedirectAttributes f,@PathVariable Long o,@RequestParam String nombre,@RequestParam Oficio oficio){return ejecutar(()->s.trabajador(u(a),o,nombre,oficio),f,"/obras/"+o+"/personal");}
    @PostMapping("/obras/{o}/personal/{id}/disponibilidad") public String disponibilidad(Authentication a,RedirectAttributes f,@PathVariable Long o,@PathVariable Long id,@RequestParam boolean disponible){return ejecutar(()->s.disponibilidad(u(a),o,id,disponible),f,"/obras/"+o+"/personal");}
    @PostMapping("/obras/{o}/materiales") public String material(Authentication a,RedirectAttributes f,@PathVariable Long o,@RequestParam String nombre,@RequestParam String unidad,@RequestParam String ubicacion){return ejecutar(()->s.material(u(a),o,nombre,unidad,ubicacion),f,"/obras/"+o+"/materiales");}
    @PostMapping("/obras/{o}/materiales/movimiento") public String movimiento(Authentication a,RedirectAttributes f,@PathVariable Long o,@RequestParam Long material,@RequestParam BigDecimal cantidad,@RequestParam boolean salida,@RequestParam String motivo){return ejecutar(()->s.movimiento(u(a),o,material,cantidad,salida,motivo),f,"/obras/"+o+"/materiales");}
    @PostMapping("/obras/{o}/materiales/necesidad") public String necesidad(Authentication a,RedirectAttributes f,@PathVariable Long o,@RequestParam Long ticket,@RequestParam Long material,@RequestParam BigDecimal cantidad){return ejecutar(()->s.necesidad(u(a),o,ticket,material,cantidad),f,"/obras/"+o+"/materiales");}
    @PostMapping("/obras/{o}/riesgos/evaluar") public String evaluar(Authentication a,RedirectAttributes f,@PathVariable Long o,@RequestParam Long ticket){return ejecutar(()->s.evaluar(u(a),o,ticket),f,"/obras/"+o+"/riesgos");}
    @PostMapping("/obras/{o}/riesgos/{id}/seguimiento") public String seguimiento(Authentication a,RedirectAttributes f,@PathVariable Long o,@PathVariable Long id,@RequestParam String decision,@RequestParam String motivo){return ejecutar(()->s.seguimiento(u(a),o,id,decision,motivo),f,"/obras/"+o+"/riesgos");}
    @PostMapping("/obras/{o}/riesgos/demo") public String demo(Authentication a,RedirectAttributes f,@PathVariable Long o){return ejecutar(()->s.prepararDemo(u(a),o),f,"/obras/"+o+"/riesgos");}
    @GetMapping("/modelos-ia") public String modelos(Authentication a,Model m){m.addAttribute("usuario",u(a));m.addAttribute("modelos",s.modelos(u(a)));m.addAttribute("oficios",Oficio.values());m.addAttribute("admin",a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_ADMIN")));return "cor/modelos";}
    @PostMapping("/modelos-ia/entrenar") public String entrenar(Authentication a,RedirectAttributes f,@RequestParam Oficio oficio){return ejecutar(()->s.entrenar(u(a),oficio),f,"/modelos-ia");}
    @PostMapping("/modelos-ia/{id}/autorizar") public String autorizar(Authentication a,RedirectAttributes f,@PathVariable Long id,@RequestParam String observaciones){return ejecutar(()->s.autorizar(u(a),id,observaciones),f,"/modelos-ia");}
    @PostMapping("/modelos-ia/{id}/activar") public String activar(Authentication a,RedirectAttributes f,@PathVariable Long id){return ejecutar(()->s.activar(u(a),id),f,"/modelos-ia");}
}
