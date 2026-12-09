package cr.fezu.obraflow.cor;

import cr.fezu.obraflow.gdu.Usuario;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="impedimentos")
public class Impedimento {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @ManyToOne(optional=false) @JoinColumn(name="ticket_id") Ticket ticket;
    @ManyToOne(optional=false) @JoinColumn(name="responsable_id") Usuario responsable;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) CausaImpedimento causa;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) EstadoTicket estadoAnterior;
    @Column(nullable=false,length=1000) String descripcion;
    @Column(nullable=false) LocalDateTime apertura;
    @Column(nullable=false) boolean resuelto=false;
    @Column(length=1000) String solucion;
    @ManyToOne @JoinColumn(name="resolutor_id") Usuario resolutor;
    LocalDateTime cierre;
    protected Impedimento() {}
    public Long getId(){return id;}
    public Usuario getResponsable(){return responsable;}
    public CausaImpedimento getCausa(){return causa;}
    public String getDescripcion(){return descripcion;}
    public LocalDateTime getApertura(){return apertura;}
    public boolean isResuelto(){return resuelto;}
    public String getSolucion(){return solucion;}
}
