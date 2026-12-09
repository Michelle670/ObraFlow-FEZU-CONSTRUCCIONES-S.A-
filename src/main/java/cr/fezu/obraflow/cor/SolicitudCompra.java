package cr.fezu.obraflow.cor;
import jakarta.persistence.*;
import java.math.*;
import java.time.*;
@Entity @Table(name="solicitudes_compra")
public class SolicitudCompra {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
@Version Long version;
public Long getId(){return id;}
@Column(nullable=false) Long obraId;
public Long getObraId(){return obraId;}
@Column(nullable=false) Long ticketId;
public Long getTicketId(){return ticketId;}
@Column(nullable=false) Long partidaId;
public Long getPartidaId(){return partidaId;}
@Column(nullable=false) Long materialId;
public Long getMaterialId(){return materialId;}
@Column(nullable=false,precision=14,scale=3) BigDecimal cantidad;
public BigDecimal getCantidad(){return cantidad;}
@Column(nullable=false) LocalDate fechaRequerida;
public LocalDate getFechaRequerida(){return fechaRequerida;}
@Column(nullable=false,length=500) String justificacion;
public String getJustificacion(){return justificacion;}
@Column(nullable=false) boolean requiereConformidad;
public boolean getRequiereConformidad(){return requiereConformidad;}
 Long ofertaId;
public Long getOfertaId(){return ofertaId;}
@Column(nullable=false,length=300) String conformidad="";
public String getConformidad(){return conformidad;}
@Column(nullable=false,length=100) String autorConformidad="";
public String getAutorConformidad(){return autorConformidad;}
 LocalDateTime fechaConformidad;
public LocalDateTime getFechaConformidad(){return fechaConformidad;}
@Column(nullable=false,length=35) String estado="SOLICITADA";
public String getEstado(){return estado;}
@Column(nullable=false,length=100) String autor;
public String getAutor(){return autor;}
@Column(nullable=false,length=100) String aprobador="";
public String getAprobador(){return aprobador;}
 LocalDateTime fechaDecision;
public LocalDateTime getFechaDecision(){return fechaDecision;}
@Column(nullable=false,length=200) String motivoDecision="";
public String getMotivoDecision(){return motivoDecision;}
 LocalDateTime fechaOrden;
public LocalDateTime getFechaOrden(){return fechaOrden;}
 LocalDateTime fechaRecepcion;
public LocalDateTime getFechaRecepcion(){return fechaRecepcion;}
protected SolicitudCompra(){}

}
