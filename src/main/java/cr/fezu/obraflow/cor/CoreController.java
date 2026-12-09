package cr.fezu.obraflow.cor;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.*;
import static org.springframework.format.annotation.DateTimeFormat.ISO.DATE;

@Controller @RequestMapping("/obras")
public class CoreController {
    private final CoreService core;
    public CoreController(CoreService core){this.core=core;}
    private void contexto(Authentication auth,Model m){m.addAttribute("usuario",auth.getName());m.addAttribute("propietario",core.esPropietario(auth.getName()));}
    private String obraUrl(Long obra){return "redirect:/obras/"+obra;}
    private String ticketUrl(Long obra,Long id){return obraUrl(obra)+"/tickets/"+id;}
    private String ejecutar(Runnable accion,RedirectAttributes flash,String ok,String url){
        try{accion.run();flash.addFlashAttribute("exito",ok);}
        catch(IllegalArgumentException e){flash.addFlashAttribute("error",e.getMessage());}
        catch(OptimisticLockingFailureException e){flash.addFlashAttribute("error","El registro cambió. Recargue y vuelva a intentarlo.");}
        catch(DataIntegrityViolationException e){flash.addFlashAttribute("error","No se guardó el registro. Revise los datos y las relaciones.");}
        return url;
    }
    @GetMapping
    public String obras(Authentication a,Model m,@RequestParam(name="q",defaultValue="") String q){contexto(a,m);m.addAttribute("obras",core.listar(a.getName(),q));m.addAttribute("q",q);if(core.esPropietario(a.getName()))m.addAttribute("clientes",core.clientes(a.getName()));return "cor/obras";}
    @PostMapping
    public String crear(Authentication a,RedirectAttributes f,@RequestParam String nombre,@RequestParam String ubicacion,@RequestParam String descripcion,@RequestParam @DateTimeFormat(iso=DATE) LocalDate inicio,@RequestParam @DateTimeFormat(iso=DATE) LocalDate fin,@RequestParam Long cliente){return ejecutar(()->core.crearObra(a.getName(),nombre,ubicacion,descripcion,inicio,fin,cliente),f,"La obra fue registrada correctamente.","redirect:/obras");}
    @GetMapping("/{obra}")
    public String detalle(Authentication a,Model m,@PathVariable Long obra){
        contexto(a,m);String u=a.getName();m.addAttribute("obra",core.obtenerObra(u,obra));m.addAttribute("etapas",core.etapas(u,obra));m.addAttribute("tickets",core.tickets(u,obra));m.addAttribute("supervisores",core.supervisores(u,obra));m.addAttribute("prioridades",Prioridad.values());m.addAttribute("oficios",Oficio.values());
        if(core.esPropietario(u)){m.addAttribute("accesos",core.accesos(u,obra));m.addAttribute("candidatos",core.candidatosAcceso(u));}return "cor/obra";
    }
    @PostMapping("/{obra}/accesos")
    public String acceso(Authentication a,RedirectAttributes f,@PathVariable Long obra,@RequestParam Long usuario,@RequestParam(defaultValue="false") boolean publicar){return ejecutar(()->core.asignarAcceso(a.getName(),obra,usuario,publicar),f,"Acceso registrado correctamente.",obraUrl(obra));}
    @PostMapping("/{obra}/accesos/retirar") public String retirar(Authentication a,RedirectAttributes f,@PathVariable Long obra,@RequestParam Long usuario,@RequestParam String motivo){return ejecutar(()->core.retirarAcceso(a.getName(),obra,usuario,motivo),f,"Acceso retirado.",obraUrl(obra));}
    @PostMapping("/{obra}/tickets/{id}/editar") public String editar(Authentication a,RedirectAttributes f,@PathVariable Long obra,@PathVariable Long id,@RequestParam Long version,@RequestParam String titulo,@RequestParam String descripcion,@RequestParam String ubicacion,@RequestParam String criterios){return ejecutar(()->core.editarTicket(a.getName(),obra,id,version,titulo,descripcion,ubicacion,criterios),f,"Ticket actualizado.",ticketUrl(obra,id));}
    @PostMapping("/{obra}/tickets/{id}/prioridad") public String prioridad(Authentication a,RedirectAttributes f,@PathVariable Long obra,@PathVariable Long id,@RequestParam Prioridad prioridad,@RequestParam String motivo){return ejecutar(()->core.priorizar(a.getName(),obra,id,prioridad,motivo),f,"Prioridad actualizada.",ticketUrl(obra,id));}
    @PostMapping("/{obra}/etapas")
    public String etapa(Authentication a,RedirectAttributes f,@PathVariable Long obra,@RequestParam String nombre,@RequestParam(defaultValue="") String descripcion,@RequestParam int orden){return ejecutar(()->core.crearEtapa(a.getName(),obra,nombre,descripcion,orden),f,"Etapa registrada correctamente.",obraUrl(obra));}
    @PostMapping("/{obra}/tickets")
    public String crearTicket(Authentication a,RedirectAttributes f,@PathVariable Long obra,@RequestParam Long etapa,@RequestParam Long responsable,@RequestParam String titulo,@RequestParam String descripcion,@RequestParam String ubicacion,@RequestParam String criterios,@RequestParam @DateTimeFormat(iso=DATE) LocalDate inicio,@RequestParam @DateTimeFormat(iso=DATE) LocalDate fin,@RequestParam Prioridad prioridad,@RequestParam Oficio oficio){return ejecutar(()->core.crearTicket(a.getName(),obra,etapa,responsable,titulo,descripcion,ubicacion,criterios,inicio,fin,prioridad,oficio),f,"Ticket registrado correctamente.",obraUrl(obra));}
    @GetMapping("/{obra}/kanban")
    public String kanban(Authentication a,Model m,@PathVariable Long obra,@RequestParam(name="q",defaultValue="") String q,@RequestParam(name="prioridad",defaultValue="") String prioridad){
        contexto(a,m);String u=a.getName();m.addAttribute("obra",core.obtenerObra(u,obra));m.addAttribute("estados",EstadoTicket.values());m.addAttribute("prioridades",Prioridad.values());m.addAttribute("q",q);m.addAttribute("prioridad",prioridad);
        String buscado=q.strip().toLowerCase(Locale.ROOT);Map<EstadoTicket,List<Ticket>> columnas=new EnumMap<>(EstadoTicket.class);
        for(EstadoTicket e:EstadoTicket.values())columnas.put(e,new ArrayList<>());
        for(Ticket t:core.tickets(u,obra))if(!t.cancelado&&(prioridad.isBlank()||t.prioridad.name().equals(prioridad))&&(t.getCodigo()+" "+t.titulo+" "+t.responsable.getNombre()).toLowerCase(Locale.ROOT).contains(buscado))columnas.get(t.estado).add(t);
        columnas.values().forEach(l->l.sort(Comparator.comparingInt((Ticket x)->switch(x.prioridad){case ALTA->0;case MEDIA->1;case BAJA->2;}).thenComparing(x->x.finPrevisto).thenComparing(x->x.id)));
        m.addAttribute("columnas",columnas);return "cor/kanban";
    }
    @GetMapping("/{obra}/tickets/{id}")
    public String ticket(Authentication a,Model m,@PathVariable Long obra,@PathVariable Long id){
        contexto(a,m);String u=a.getName();Ticket t=core.obtenerTicket(u,obra,id);m.addAttribute("obra",t.getObra());m.addAttribute("ticket",t);m.addAttribute("subtareas",core.subtareas(u,obra,id));m.addAttribute("prioridades",Prioridad.values());m.addAttribute("dependencias",core.dependencias(u,obra,id));m.addAttribute("otros",core.tickets(u,obra).stream().filter(x->!x.getId().equals(id)&&!x.isCancelado()).toList());m.addAttribute("reportes",core.reportes(u,obra,id));m.addAttribute("impedimentos",core.impedimentos(u,obra,id));m.addAttribute("historial",core.historial(u,obra,id));m.addAttribute("supervisores",core.supervisores(u,obra));m.addAttribute("causas",CausaImpedimento.values());m.addAttribute("hoy",LocalDate.now());return "cor/ticket";
    }
    @PostMapping("/{obra}/tickets/{id}/subtareas")
    public String subtarea(Authentication a,RedirectAttributes f,@PathVariable Long obra,@PathVariable Long id,@RequestParam Long responsable,@RequestParam String titulo,@RequestParam String descripcion,@RequestParam String criterios,@RequestParam @DateTimeFormat(iso=DATE) LocalDate inicio,@RequestParam @DateTimeFormat(iso=DATE) LocalDate fin){
        return ejecutar(()->core.crearSubtarea(a.getName(),obra,id,responsable,titulo,descripcion,criterios,inicio,fin),f,"Subtarea registrada.",ticketUrl(obra,id));
    }
    @PostMapping("/{obra}/kanban/{id}/iniciar")
    public String iniciarKanban(Authentication a,RedirectAttributes f,@PathVariable Long obra,@PathVariable Long id){return ejecutar(()->core.iniciar(a.getName(),obra,id),f,"Ticket iniciado desde el tablero.",obraUrl(obra)+"/kanban");}
    @PostMapping("/{obra}/tickets/{id}/dependencias")
    public String dependencia(Authentication a,RedirectAttributes f,@PathVariable Long obra,@PathVariable Long id,@RequestParam Long previo){return ejecutar(()->core.agregarDependencia(a.getName(),obra,id,previo),f,"Dependencia registrada.",ticketUrl(obra,id));}
    @PostMapping("/{obra}/tickets/{id}/iniciar")
    public String iniciar(Authentication a,RedirectAttributes f,@PathVariable Long obra,@PathVariable Long id){return ejecutar(()->core.iniciar(a.getName(),obra,id),f,"El trabajo fue iniciado.",ticketUrl(obra,id));}
    @PostMapping("/{obra}/tickets/{id}/responsable")
    public String responsable(Authentication a,RedirectAttributes f,@PathVariable Long obra,@PathVariable Long id,@RequestParam Long responsable,@RequestParam String motivo){return ejecutar(()->core.responsable(a.getName(),obra,id,responsable,motivo),f,"Responsable actualizado.",ticketUrl(obra,id));}
    @PostMapping("/{obra}/tickets/{id}/avance")
    public String avance(Authentication a,RedirectAttributes f,@PathVariable Long obra,@PathVariable Long id,@RequestParam @DateTimeFormat(iso=DATE) LocalDate fecha,@RequestParam BigDecimal porcentaje,@RequestParam String descripcion){return ejecutar(()->core.avance(a.getName(),obra,id,fecha,porcentaje,descripcion),f,"El avance fue registrado.",ticketUrl(obra,id));}
    @PostMapping("/{obra}/tickets/{id}/bloquear")
    public String bloquear(Authentication a,RedirectAttributes f,@PathVariable Long obra,@PathVariable Long id,@RequestParam CausaImpedimento causa,@RequestParam Long responsable,@RequestParam String descripcion){return ejecutar(()->core.bloquear(a.getName(),obra,id,causa,responsable,descripcion),f,"Impedimento registrado.",ticketUrl(obra,id));}
    @PostMapping("/{obra}/tickets/{id}/resolver")
    public String resolver(Authentication a,RedirectAttributes f,@PathVariable Long obra,@PathVariable Long id,@RequestParam Long impedimento,@RequestParam String solucion){return ejecutar(()->core.resolver(a.getName(),obra,id,impedimento,solucion),f,"Impedimento resuelto.",ticketUrl(obra,id));}
    @PostMapping("/{obra}/tickets/{id}/revision")
    public String revision(Authentication a,RedirectAttributes f,@PathVariable Long obra,@PathVariable Long id,@RequestParam @DateTimeFormat(iso=DATE) LocalDate fin,@RequestParam Long reporte,@RequestParam String resumen){return ejecutar(()->core.solicitarRevision(a.getName(),obra,id,fin,reporte,resumen),f,"El trabajo fue enviado a revisión.",ticketUrl(obra,id));}
    @PostMapping("/{obra}/tickets/{id}/aceptar")
    public String aceptar(Authentication a,RedirectAttributes f,@PathVariable Long obra,@PathVariable Long id,@RequestParam(required=false) List<Integer> criterios,@RequestParam String descripcion){return ejecutar(()->core.aceptar(a.getName(),obra,id,criterios,descripcion),f,"Trabajo aceptado. Publicación al cliente pendiente de su módulo.",ticketUrl(obra,id));}
    @PostMapping("/{obra}/tickets/{id}/corregir")
    public String corregir(Authentication a,RedirectAttributes f,@PathVariable Long obra,@PathVariable Long id,@RequestParam(required=false) List<Integer> incumplidos,@RequestParam String observaciones){return ejecutar(()->core.corregir(a.getName(),obra,id,incumplidos,observaciones),f,"Trabajo devuelto para corrección.",ticketUrl(obra,id));}
}
