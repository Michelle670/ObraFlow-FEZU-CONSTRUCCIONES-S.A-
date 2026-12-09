package cr.fezu.obraflow.cor;
import jakarta.persistence.*;
import java.time.*;
@Entity @Table(name="publicaciones_obra")
public class PublicacionObra {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @Version Long version;
 @Column(nullable=false) Long obraId;
 @Column(nullable=false,length=100) String titulo;
 @Column(nullable=false,length=1000) String texto;
 @Column(nullable=false,length=100) String autor;
 @Column(nullable=false) LocalDateTime momento;
 @Column(nullable=false) boolean publicada;
 protected PublicacionObra(){}
 public Long getId(){return id;} public String getTitulo(){return titulo;} public String getTexto(){return texto;} public String getAutor(){return autor;} public LocalDateTime getMomento(){return momento;} public boolean isPublicada(){return publicada;}
}
