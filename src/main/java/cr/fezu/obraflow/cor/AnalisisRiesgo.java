package cr.fezu.obraflow.cor;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
@Entity @Table(name="analisis_riesgo")
public class AnalisisRiesgo {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(nullable=false) Long obraId; @Column(nullable=false) Long ticketId; Long modeloId; @Enumerated(EnumType.STRING) @Column(nullable=false) Oficio oficio; @Column(nullable=false) LocalDateTime captura; @Column(nullable=false) LocalDate inicio; @Column(nullable=false) LocalDate fin; @Column(nullable=false) long duracion; @Column(nullable=false) long restantes; @Column(nullable=false,precision=5,scale=2) BigDecimal avance; @Column(nullable=false) boolean material; @Column(nullable=false) long personal; @Column(nullable=false) long dependencias; @Column(nullable=false) boolean impedimento; @Column(nullable=false,length=50) String resultado; @Column(length=2000) String explicacion; @Column(length=100) String autor; @Column(length=30) String seguimiento; @Column(length=500) String motivo; @Column(length=100) String revisor; LocalDateTime revision;
    protected AnalisisRiesgo() {}
    public Long getId(){return id;}
    public Long getTicketId(){return ticketId;}
    public Long getModeloId(){return modeloId;}
    public Oficio getOficio(){return oficio;}
    public LocalDateTime getCaptura(){return captura;}
    public LocalDate getInicio(){return inicio;}
    public LocalDate getFin(){return fin;}
    public long getDuracion(){return duracion;}
    public long getRestantes(){return restantes;}
    public BigDecimal getAvance(){return avance;}
    public boolean isMaterial(){return material;}
    public long getPersonal(){return personal;}
    public long getDependencias(){return dependencias;}
    public boolean isImpedimento(){return impedimento;}
    public String getResultado(){return resultado;}
    public String getExplicacion(){return explicacion;}
    public String getAutor(){return autor;}
    public String getSeguimiento(){return seguimiento;}
    public String getMotivo(){return motivo;}
    public String getRevisor(){return revisor;}
}
