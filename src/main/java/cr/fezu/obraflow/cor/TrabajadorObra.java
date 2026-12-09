package cr.fezu.obraflow.cor;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
@Entity @Table(name="personal_obra")
public class TrabajadorObra {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(nullable=false) Long obraId; @Column(nullable=false,length=120) String nombre; @Enumerated(EnumType.STRING) @Column(nullable=false) Oficio oficio; @Column(nullable=false) boolean disponible=true; @Version Long version;
    protected TrabajadorObra() {}
    public Long getId(){return id;}
    public Long getObraId(){return obraId;}
    public String getNombre(){return nombre;}
    public Oficio getOficio(){return oficio;}
    public boolean isDisponible(){return disponible;}
}
