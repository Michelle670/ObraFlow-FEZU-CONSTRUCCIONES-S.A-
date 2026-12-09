package cr.fezu.obraflow.cor;
import jakarta.persistence.*;
import java.math.*;
import java.time.*;
@Entity @Table(name="proveedores_compra")
public class ProveedorCompra {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
@Version Long version;
public Long getId(){return id;}
@Column(nullable=false) Long obraId;
public Long getObraId(){return obraId;}
@Column(nullable=false,length=120) String nombre;
public String getNombre(){return nombre;}
@Column(nullable=false,length=150) String contacto;
public String getContacto(){return contacto;}
@Column(nullable=false) boolean activo=true;
public boolean getActivo(){return activo;}
protected ProveedorCompra(){}

}
