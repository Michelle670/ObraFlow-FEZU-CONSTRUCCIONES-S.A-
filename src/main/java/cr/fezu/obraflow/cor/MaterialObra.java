package cr.fezu.obraflow.cor;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
@Entity @Table(name="materiales_obra")
public class MaterialObra {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(nullable=false) Long obraId; @Column(nullable=false,length=100) String nombre; @Column(nullable=false,length=30) String unidad; @Column(nullable=false,length=120) String ubicacion; @Column(nullable=false,precision=14,scale=3) BigDecimal saldo=BigDecimal.ZERO; @Version Long version;
    protected MaterialObra() {}
    public Long getId(){return id;}
    public Long getObraId(){return obraId;}
    public String getNombre(){return nombre;}
    public String getUnidad(){return unidad;}
    public String getUbicacion(){return ubicacion;}
    public BigDecimal getSaldo(){return saldo;}
}
