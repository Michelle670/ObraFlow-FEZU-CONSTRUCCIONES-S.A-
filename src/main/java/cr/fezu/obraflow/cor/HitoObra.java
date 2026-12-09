package cr.fezu.obraflow.cor;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;
@Entity @Table(name="hitos_obra")
public class HitoObra {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @Column(nullable=false) Long obraId;
 @Column(nullable=false) Long etapaId;
 @Column(nullable=false,length=100) String nombre;
 @Column(nullable=false) LocalDate fecha;
 @Column(nullable=false) boolean cumplido;
 @Column(nullable=false,length=100) String autor;
 @Column(nullable=false) LocalDateTime registro;
 @ElementCollection @CollectionTable(name="hito_tickets",joinColumns=@JoinColumn(name="hito_id")) @Column(name="ticket_id",nullable=false) Set<Long> requeridos=new LinkedHashSet<>();
 protected HitoObra(){}
}
