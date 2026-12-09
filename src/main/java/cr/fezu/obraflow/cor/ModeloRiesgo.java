package cr.fezu.obraflow.cor;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
@Entity @Table(name="modelos_riesgo")
public class ModeloRiesgo {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Enumerated(EnumType.STRING) @Column(nullable=false) Oficio oficio; @Column(nullable=false) LocalDateTime creado; @Column(nullable=false,length=100) String autor; @Lob @Column(nullable=false,columnDefinition="LONGTEXT") String artefacto; @Column(nullable=false) double f1; @Column(nullable=false) double baseline; @Column(nullable=false) double precisionModelo; @Column(nullable=false) double recallModelo; @Column(nullable=false,length=160) String dataset; @Column(nullable=false,length=30) String estado="CANDIDATO"; @Column(length=500) String observaciones; @Column(length=100) String autorizador; @Column(length=100) String activador;
    protected ModeloRiesgo() {}
    public Long getId(){return id;}
    public Oficio getOficio(){return oficio;}
    public LocalDateTime getCreado(){return creado;}
    public String getAutor(){return autor;}
    public double getF1(){return f1;}
    public double getBaseline(){return baseline;}
    public double getPrecisionModelo(){return precisionModelo;}
    public double getRecallModelo(){return recallModelo;}
    public String getDataset(){return dataset;}
    public String getEstado(){return estado;}
    public String getObservaciones(){return observaciones;}
}
