package cr.fezu.obraflow.cor;
import jakarta.persistence.*;
import java.math.*;
import java.time.*;
@Entity @Table(name="gastos_obra")
public class GastoObra {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
@Version Long version;
public Long getId(){return id;}
@Column(nullable=false) Long obraId;
public Long getObraId(){return obraId;}
@Column(nullable=false) Long partidaId;
public Long getPartidaId(){return partidaId;}
 Long solicitudId;
public Long getSolicitudId(){return solicitudId;}
@Column(nullable=false,length=120) String beneficiario;
public String getBeneficiario(){return beneficiario;}
@Column(nullable=false,length=100) String comprobante;
public String getComprobante(){return comprobante;}
@Column(nullable=false) LocalDate fecha;
public LocalDate getFecha(){return fecha;}
@Column(nullable=false,precision=18,scale=2) BigDecimal importe;
public BigDecimal getImporte(){return importe;}
@Column(nullable=false,length=100) String autor;
public String getAutor(){return autor;}
protected GastoObra(){}

}
