package cr.fezu.obraflow.cor;
import jakarta.persistence.*;
import java.math.*;
import java.time.*;
@Entity @Table(name="partidas_presupuesto")
public class PartidaPresupuesto {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
@Version Long version;
public Long getId(){return id;}
@Column(nullable=false) Long obraId;
public Long getObraId(){return obraId;}
@Column(nullable=false) Long presupuestoId;
public Long getPresupuestoId(){return presupuestoId;}
@Column(nullable=false,length=30) String codigo;
public String getCodigo(){return codigo;}
@Column(nullable=false,length=100) String nombre;
public String getNombre(){return nombre;}
@Column(nullable=false,length=60) String categoria;
public String getCategoria(){return categoria;}
@Column(nullable=false,length=30) String unidad;
public String getUnidad(){return unidad;}
@Column(nullable=false,precision=14,scale=3) BigDecimal cantidad;
public BigDecimal getCantidad(){return cantidad;}
@Column(nullable=false,precision=18,scale=2) BigDecimal costoUnitario;
public BigDecimal getCostoUnitario(){return costoUnitario;}
protected PartidaPresupuesto(){}
public BigDecimal getImporte(){return cantidad.multiply(costoUnitario).setScale(2,RoundingMode.HALF_UP);}
}
