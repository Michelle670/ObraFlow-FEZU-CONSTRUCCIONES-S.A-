package cr.fezu.obraflow.cor;
import jakarta.persistence.*;
import java.math.*;
import java.time.*;
@Entity @Table(name="presupuestos_obra")
public class PresupuestoObra {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
@Version Long version;
public Long getId(){return id;}
@Column(nullable=false) Long obraId;
public Long getObraId(){return obraId;}
@Column(nullable=false) int numeroVersion;
public int getNumeroVersion(){return numeroVersion;}
@Column(nullable=false,length=3) String moneda;
public String getMoneda(){return moneda;}
@Column(nullable=false,length=100) String nombre;
public String getNombre(){return nombre;}
@Column(nullable=false,length=1000) String descripcion;
public String getDescripcion(){return descripcion;}
@Column(nullable=false) LocalDate fecha;
public LocalDate getFecha(){return fecha;}
@Column(nullable=false,length=32) String estado="BORRADOR";
public String getEstado(){return estado;}
@Column(nullable=false,length=100) String autor;
public String getAutor(){return autor;}
@Column(nullable=false,length=100) String revisor="";
public String getRevisor(){return revisor;}
@Column(nullable=false,length=200) String observaciones="";
public String getObservaciones(){return observaciones;}
 LocalDateTime fechaDecision;
public LocalDateTime getFechaDecision(){return fechaDecision;}
protected PresupuestoObra(){}

}
