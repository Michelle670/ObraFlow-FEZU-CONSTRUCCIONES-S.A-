package cr.fezu.obraflow.cor;

import cr.fezu.obraflow.gdu.Usuario;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity @Table(name="obras")
public class Obra {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(nullable=false,length=100) String nombre;
    @Column(nullable=false,length=200) String ubicacion;
    @Column(nullable=false,length=1000) String descripcion;
    @Column(nullable=false) LocalDate inicioPrevisto;
    @Column(nullable=false) LocalDate finPrevisto;
    @ManyToOne(optional=false) @JoinColumn(name="cliente_id") Usuario cliente;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) EstadoObra estado=EstadoObra.PREPARACION;
    @Version Long version;
    protected Obra() {}
    public Long getId(){return id;}
    public String getNombre(){return nombre;}
    public String getUbicacion(){return ubicacion;}
    public String getDescripcion(){return descripcion;}
    public LocalDate getInicioPrevisto(){return inicioPrevisto;}
    public LocalDate getFinPrevisto(){return finPrevisto;}
    public Usuario getCliente(){return cliente;}
    public EstadoObra getEstado(){return estado;}
}
