package cr.fezu.obraflow.cor;

import cr.fezu.obraflow.gdu.Usuario;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="eventos_core")
public class EventoCore {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @ManyToOne(optional=false) @JoinColumn(name="obra_id") Obra obra;
    @ManyToOne @JoinColumn(name="ticket_id") Ticket ticket;
    @ManyToOne(optional=false) @JoinColumn(name="autor_id") Usuario autor;
    @Column(nullable=false,length=50) String accion;
    @Column(nullable=false,length=1500) String detalle;
    @Column(nullable=false) LocalDateTime momento;
    protected EventoCore() {}
    public Long getId(){return id;}
    public Usuario getAutor(){return autor;}
    public String getAccion(){return accion;}
    public String getDetalle(){return detalle;}
    public LocalDateTime getMomento(){return momento;}
}
