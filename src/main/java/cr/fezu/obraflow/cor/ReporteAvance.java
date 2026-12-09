package cr.fezu.obraflow.cor;

import cr.fezu.obraflow.gdu.Usuario;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
@Entity @Table(name="reportes_avance")
public class ReporteAvance {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @ManyToOne(optional=false) @JoinColumn(name="ticket_id") Ticket ticket;
    @ManyToOne(optional=false) @JoinColumn(name="autor_id") Usuario autor;
    @Column(nullable=false) LocalDate fecha;
    @Column(nullable=false) LocalDateTime registrado;
    @Column(nullable=false,precision=5,scale=2) BigDecimal porcentaje;
    @Column(nullable=false,length=1000) String descripcion;
    @Column(nullable=false,length=30) String estado="PENDIENTE_REVISION";
    protected ReporteAvance() {}
    public Long getId(){return id;}
    public Usuario getAutor(){return autor;}
    public LocalDate getFecha(){return fecha;}
    public LocalDateTime getRegistrado(){return registrado;}
    public BigDecimal getPorcentaje(){return porcentaje;}
    public String getDescripcion(){return descripcion;}
    public String getEstado(){return estado;}
}
