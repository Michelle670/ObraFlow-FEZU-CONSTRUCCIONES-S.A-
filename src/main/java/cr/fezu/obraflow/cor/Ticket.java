package cr.fezu.obraflow.cor;

import cr.fezu.obraflow.gdu.Usuario;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name="tickets")
public class Ticket {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @ManyToOne(optional=false) @JoinColumn(name="obra_id") Obra obra;
    @ManyToOne(optional=false) @JoinColumn(name="etapa_id") Etapa etapa;
    @ManyToOne(optional=false) @JoinColumn(name="responsable_id") Usuario responsable;
    @Column(nullable=false,length=100) String titulo;
    @Column(nullable=false,length=1000) String descripcion;
    @Column(nullable=false,length=200) String ubicacion;
    @Column(nullable=false,length=1000) String criterios;
    @Column(nullable=false) LocalDate inicioPrevisto;
    @Column(nullable=false) LocalDate finPrevisto;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) EstadoTicket estado=EstadoTicket.PENDIENTE;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=15) Prioridad prioridad;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) Oficio oficio;
    @Column(nullable=false,precision=5,scale=2) BigDecimal avance=BigDecimal.ZERO;
    @Column(nullable=false) boolean cancelado=false;
    LocalDateTime inicioReal;
    LocalDate finRealDeclarado;
    LocalDate finRealVerificado;
    LocalDateTime momentoSolicitud;
    Long reporteRevisionId;
    @ManyToOne @JoinColumn(name="padre_id") Ticket padre;
    @Version Long version;
    public Ticket getPadre(){return padre;}
    protected Ticket() {}
    public Long getId(){return id;}
    public Long getVersion(){return version;}
    public String getCodigo(){return "T"+id;}
    public Obra getObra(){return obra;}
    public Etapa getEtapa(){return etapa;}
    public Usuario getResponsable(){return responsable;}
    public String getTitulo(){return titulo;}
    public String getDescripcion(){return descripcion;}
    public String getUbicacion(){return ubicacion;}
    public String getCriterios(){return criterios;}
    public List<String> getCriteriosLista(){return criterios.lines().map(String::strip).filter(s->!s.isEmpty()).toList();}
    public LocalDate getInicioPrevisto(){return inicioPrevisto;}
    public LocalDate getFinPrevisto(){return finPrevisto;}
    public EstadoTicket getEstado(){return estado;}
    public Prioridad getPrioridad(){return prioridad;}
    public Oficio getOficio(){return oficio;}
    public BigDecimal getAvance(){return avance;}
    public boolean isCancelado(){return cancelado;}
    public LocalDateTime getInicioReal(){return inicioReal;}
    public LocalDate getFinRealDeclarado(){return finRealDeclarado;}
    public LocalDate getFinRealVerificado(){return finRealVerificado;}
    public Long getReporteRevisionId(){return reporteRevisionId;}
    public boolean isAtrasado(){return !cancelado && estado!=EstadoTicket.COMPLETADO && finPrevisto.isBefore(LocalDate.now());}
}
