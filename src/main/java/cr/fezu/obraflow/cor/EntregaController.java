package cr.fezu.obraflow.cor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.core.io.ClassPathResource;
import java.time.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
@Controller
public class EntregaController {
 private final CoreService core; private final EntregaService s;
 public EntregaController(CoreService core,EntregaService s){this.core=core;this.s=s;}
 private void base(Authentication a,Model m,Long o){m.addAttribute("usuario",a.getName());m.addAttribute("obra",core.obtenerObra(a.getName(),o));m.addAttribute("propietario",core.esPropietario(a.getName()));}
 private String run(Runnable r,RedirectAttributes f,String url){try{r.run();f.addFlashAttribute("exito","Operación guardada correctamente.");}catch(IllegalArgumentException ex){f.addFlashAttribute("error",ex.getMessage());}return "redirect:"+url;}
 private String url(Long o,String vista){return "/obras/"+o+"/"+vista;}
 private byte[] bytes(MultipartFile f){try{if(f.isEmpty()||f.getSize()>20L*1024*1024)throw new IllegalArgumentException("Archivo obligatorio, máximo 20 MB.");return f.getBytes();}catch(IOException e){throw new IllegalArgumentException("No se pudo leer el archivo.");}}
 @GetMapping({"/obras/expediente","/obras/dashboard"}) public String selector(Authentication a,Model m,jakarta.servlet.http.HttpServletRequest req){m.addAttribute("usuario",a.getName());m.addAttribute("obras",core.listar(a.getName(),""));String vista=req.getRequestURI().endsWith("dashboard")?"dashboard":"expediente";m.addAttribute("vista",vista);m.addAttribute("titulo",vista.equals("dashboard")?"Dashboard y reportes":"Documentación y portal");return "cor/entrega-selector";}
 @GetMapping("/obras/{o}/expediente") public String expediente(Authentication a,Model m,@PathVariable Long o){base(a,m,o);m.addAttribute("docs",s.documentos(a.getName(),o));m.addAttribute("publicaciones",s.publicaciones(a.getName(),o));m.addAttribute("consultas",s.consultasInternas(a.getName(),o));m.addAttribute("puedePublicar",s.puedePublicar(a.getName(),o));m.addAttribute("hoy",LocalDate.now());return "cor/expediente";}
 @PostMapping("/obras/{o}/expediente/documento") public String doc(Authentication a,RedirectAttributes f,@PathVariable Long o,@RequestParam String nombre,@RequestParam String tipo,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fecha,@RequestParam MultipartFile archivo){return run(()->s.registrar(a.getName(),o,nombre,tipo,fecha,bytes(archivo)),f,url(o,"expediente"));}
 @PostMapping("/obras/{o}/expediente/documento/{id}/version") public String version(Authentication a,RedirectAttributes f,@PathVariable Long o,@PathVariable Long id,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fecha,@RequestParam String motivo,@RequestParam MultipartFile archivo){return run(()->s.version(a.getName(),o,id,fecha,motivo,bytes(archivo)),f,url(o,"expediente"));}
 @GetMapping("/obras/{o}/expediente/documento/{id}") public ResponseEntity<byte[]> descargar(Authentication a,@PathVariable Long o,@PathVariable Long id){var d=s.descargar(a.getName(),o,id);return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\""+d.nombre()+"\"").header("X-Content-Type-Options","nosniff").contentType(MediaType.parseMediaType(d.mime())).body(d.bytes());}
 @PostMapping("/obras/{o}/expediente/publicacion") public String borrador(Authentication a,RedirectAttributes f,@PathVariable Long o,@RequestParam String titulo,@RequestParam String mensaje){return run(()->s.borrador(a.getName(),o,titulo,mensaje),f,url(o,"expediente"));}
 @PostMapping("/obras/{o}/expediente/publicacion/{id}") public String publicar(Authentication a,RedirectAttributes f,@PathVariable Long o,@PathVariable Long id,@RequestParam boolean publicar){return run(()->s.publicar(a.getName(),o,id,publicar),f,url(o,"expediente"));}
 @PostMapping("/obras/{o}/expediente/consulta/{id}") public String responder(Authentication a,RedirectAttributes f,@PathVariable Long o,@PathVariable Long id,@RequestParam String respuesta){return run(()->s.responder(a.getName(),o,id,respuesta),f,url(o,"expediente"));}
 @PostMapping("/obras/{o}/expediente/demo") public String demo(Authentication a,RedirectAttributes f,@PathVariable Long o){return run(()->{try(var in=new ClassPathResource("demo/registro.png").getInputStream()){s.demo(a.getName(),o,in.readAllBytes());}catch(IOException ex){throw new IllegalArgumentException("No se pudo cargar el archivo de demostración.");}},f,url(o,"expediente"));}
 @GetMapping("/portal") public String portal(Authentication a,Model m){m.addAttribute("usuario",a.getName());m.addAttribute("obras",s.obrasCliente(a.getName()));return "cor/portal";}
 @GetMapping("/portal/{o}") public String portalObra(Authentication a,Model m,@PathVariable Long o){m.addAttribute("usuario",a.getName());m.addAttribute("obras",s.obrasCliente(a.getName()));m.addAttribute("obraId",o);m.addAttribute("publicaciones",s.portal(a.getName(),o));m.addAttribute("consultas",s.consultasCliente(a.getName(),o));return "cor/portal";}
 @PostMapping("/portal/{o}/consulta") public String consulta(Authentication a,RedirectAttributes f,@PathVariable Long o,@RequestParam String titulo,@RequestParam String mensaje){return run(()->s.consultar(a.getName(),o,titulo,mensaje),f,"/portal/"+o);}
 @PostMapping("/portal/{o}/consulta/{id}/editar") public String editarConsulta(Authentication a,RedirectAttributes f,@PathVariable Long o,@PathVariable Long id,@RequestParam String titulo,@RequestParam String mensaje){return run(()->s.editarConsulta(a.getName(),o,id,titulo,mensaje),f,"/portal/"+o);}
 @GetMapping("/obras/{o}/dashboard") public String dashboard(Authentication a,Model m,@PathVariable Long o){base(a,m,o);m.addAttribute("k",s.indicadores(a.getName(),o));m.addAttribute("riesgos",s.riesgoPanel(a.getName(),o));m.addAttribute("corte",LocalDateTime.now());m.addAttribute("tickets",core.tickets(a.getName(),o).stream().filter(t->!t.isCancelado()).toList());return "cor/dashboard";}
 @GetMapping("/obras/{o}/dashboard/csv") public ResponseEntity<byte[]> csv(Authentication a,@PathVariable Long o){return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\"tickets-obra-"+o+".csv\"").contentType(new MediaType("text","csv",StandardCharsets.UTF_8)).body(s.exportar(a.getName(),o).getBytes(StandardCharsets.UTF_8));}
}
