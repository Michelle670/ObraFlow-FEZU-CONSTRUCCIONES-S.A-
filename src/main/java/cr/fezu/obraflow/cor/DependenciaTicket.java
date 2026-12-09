package cr.fezu.obraflow.cor;

import jakarta.persistence.*;
@Entity @Table(name="dependencias_ticket",uniqueConstraints=@UniqueConstraint(columnNames={"ticket_id","previo_id"}))
public class DependenciaTicket {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @ManyToOne(optional=false) @JoinColumn(name="ticket_id") Ticket ticket;
    @ManyToOne(optional=false) @JoinColumn(name="previo_id") Ticket previo;
    protected DependenciaTicket() {}
    public Long getId(){return id;}
    public Ticket getPrevio(){return previo;}
}
