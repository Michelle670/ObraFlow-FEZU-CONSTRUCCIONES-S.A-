package cr.fezu.obraflow.gdu;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="eventos_usuario")
public class EventoUsuario {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @Column(nullable=false) Long usuarioId;
 @Column(nullable=false,length=100) String autor;
 @Column(nullable=false,length=40) String accion;
 @Column(nullable=false,length=1000) String detalle;
 @Column(nullable=false) LocalDateTime momento;
 protected EventoUsuario(){}
 public Long getId(){return id;} public String getAutor(){return autor;} public String getAccion(){return accion;} public String getDetalle(){return detalle;} public LocalDateTime getMomento(){return momento;}
}
