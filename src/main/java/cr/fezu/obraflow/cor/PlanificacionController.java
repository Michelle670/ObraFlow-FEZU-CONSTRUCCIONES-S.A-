package cr.fezu.obraflow.cor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.List;
@Controller @RequestMapping("/obras/{o}/hitos")
public class PlanificacionController {
 private final CoreService core;private final PlanificacionService s;
 public PlanificacionController(CoreService core,PlanificacionService s){this.core=core;this.s=s;}
 @GetMapping public String vista(Authentication a,Model m,@PathVariable Long o){String u=a.getName();m.addAttribute("usuario",u);m.addAttribute("obra",core.obtenerObra(u,o));m.addAttribute("etapas",core.etapas(u,o));m.addAttribute("tickets",core.tickets(u,o).stream().filter(t->!t.isCancelado()).toList());m.addAttribute("hitos",s.listar(u,o));return "cor/hitos";}
 private String ejecutar(Runnable r,RedirectAttributes f,Long o){try{r.run();f.addFlashAttribute("exito","Operación guardada correctamente.");}catch(IllegalArgumentException e){f.addFlashAttribute("error",e.getMessage());}return "redirect:/obras/"+o+"/hitos";}
 @PostMapping public String crear(Authentication a,RedirectAttributes f,@PathVariable Long o,@RequestParam Long etapa,@RequestParam String nombre,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fecha,@RequestParam(required=false) List<Long> requeridos){return ejecutar(()->s.crear(a.getName(),o,etapa,nombre,fecha,requeridos),f,o);}
 @PostMapping("/{id}/cumplir") public String cumplir(Authentication a,RedirectAttributes f,@PathVariable Long o,@PathVariable Long id){return ejecutar(()->s.cumplir(a.getName(),o,id),f,o);}
 @PostMapping("/demo") public String demo(Authentication a,RedirectAttributes f,@PathVariable Long o){return ejecutar(()->s.demo(a.getName(),o),f,o);}
}
