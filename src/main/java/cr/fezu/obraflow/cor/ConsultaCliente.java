package cr.fezu.obraflow.cor;
import jakarta.persistence.*;
import java.time.*;
@Entity @Table(name="consultas_cliente")
public class ConsultaCliente {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @Version Long version;
 @Column(nullable=false) Long obraId;
 @Column(nullable=false) Long clienteId;
 @Column(nullable=false,length=100) String titulo;
 @Column(nullable=false,length=1000) String texto;
 @Column(nullable=false,length=1000) String respuesta="";
 @Column(nullable=false,length=100) String respondidoPor="";
 @Column(nullable=false) LocalDateTime momento;
 LocalDateTime momentoRespuesta;
 protected ConsultaCliente(){}
 public Long getId(){return id;} public String getTitulo(){return titulo;} public String getTexto(){return texto;} public String getRespuesta(){return respuesta;} public LocalDateTime getMomento(){return momento;} public String getRespondidoPor(){return respondidoPor;} public LocalDateTime getMomentoRespuesta(){return momentoRespuesta;}
}
