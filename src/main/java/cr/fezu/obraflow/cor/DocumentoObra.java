package cr.fezu.obraflow.cor;
import jakarta.persistence.*;
import java.time.*;
@Entity @Table(name="documentos_obra",uniqueConstraints=@UniqueConstraint(columnNames={"obra_id","nombre","numero_version"}))
public class DocumentoObra {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @Version Long version;
 @Column(name="obra_id",nullable=false) Long obraId;
 @Column(nullable=false,length=100) String nombre;
 @Column(nullable=false,length=40) String tipo;
 @Column(nullable=false) LocalDate fecha;
 @Column(name="numero_version",nullable=false) int numeroVersion;
 @Column(nullable=false) boolean vigente=true;
 @Column(nullable=false,length=120) String archivo;
 @Column(nullable=false,length=40) String mime;
 @Column(nullable=false,length=200) String motivo;
 @Column(nullable=false,length=100) String autor;
 @Column(nullable=false) LocalDateTime registrado;
 @Lob @Column(nullable=false,columnDefinition="LONGBLOB") byte[] contenido;
 protected DocumentoObra(){}
}
