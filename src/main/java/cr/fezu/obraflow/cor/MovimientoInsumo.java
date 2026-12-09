package cr.fezu.obraflow.cor;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
@Entity @Table(name="movimientos_insumo")
public class MovimientoInsumo {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(nullable=false) Long obraId; @Column(nullable=false) Long materialId; @Column(nullable=false,precision=14,scale=3) BigDecimal cantidad; @Column(nullable=false,length=200) String motivo; @Column(nullable=false,length=100) String autor; @Column(nullable=false) LocalDateTime momento;
    protected MovimientoInsumo() {}
    public Long getId(){return id;}
    public Long getMaterialId(){return materialId;}
    public BigDecimal getCantidad(){return cantidad;}
    public String getMotivo(){return motivo;}
    public String getAutor(){return autor;}
    public LocalDateTime getMomento(){return momento;}
}
