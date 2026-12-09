package cr.fezu.obraflow.cor;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
@Entity @Table(name="necesidades_insumo")
public class NecesidadInsumo {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(nullable=false) Long obraId; @Column(nullable=false) Long ticketId; @Column(nullable=false) Long materialId; @Column(nullable=false,precision=14,scale=3) BigDecimal cantidad;
    protected NecesidadInsumo() {}
    public Long getId(){return id;}
    public Long getTicketId(){return ticketId;}
    public Long getMaterialId(){return materialId;}
    public BigDecimal getCantidad(){return cantidad;}
}
