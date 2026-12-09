package cr.fezu.obraflow.cor;
import jakarta.persistence.*;
import java.math.*;
import java.time.*;
@Entity @Table(name="ofertas_compra")
public class OfertaCompra {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
@Version Long version;
public Long getId(){return id;}
@Column(nullable=false) Long obraId;
public Long getObraId(){return obraId;}
@Column(nullable=false) Long solicitudId;
public Long getSolicitudId(){return solicitudId;}
@Column(nullable=false) Long proveedorId;
public Long getProveedorId(){return proveedorId;}
@Column(nullable=false,length=60) String numero;
public String getNumero(){return numero;}
@Column(nullable=false,length=500) String especificaciones;
public String getEspecificaciones(){return especificaciones;}
@Column(nullable=false,length=500) String condiciones;
public String getCondiciones(){return condiciones;}
@Column(nullable=false,precision=14,scale=3) BigDecimal cantidad;
public BigDecimal getCantidad(){return cantidad;}
@Column(nullable=false,precision=18,scale=2) BigDecimal precioUnitario;
public BigDecimal getPrecioUnitario(){return precioUnitario;}
@Column(nullable=false) LocalDate fechaEntrega;
public LocalDate getFechaEntrega(){return fechaEntrega;}
@Column(nullable=false,length=20) String disponibilidad;
public String getDisponibilidad(){return disponibilidad;}
protected OfertaCompra(){}
public BigDecimal getTotal(){return cantidad.multiply(precioUnitario).setScale(2,RoundingMode.HALF_UP);}
}
