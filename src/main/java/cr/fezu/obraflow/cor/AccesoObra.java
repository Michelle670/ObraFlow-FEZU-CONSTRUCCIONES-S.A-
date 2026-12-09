package cr.fezu.obraflow.cor;

import cr.fezu.obraflow.gdu.Usuario;
import jakarta.persistence.*;
@Entity @Table(name="accesos_obra",uniqueConstraints=@UniqueConstraint(columnNames={"obra_id","usuario_id"}))
public class AccesoObra {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @ManyToOne(optional=false) @JoinColumn(name="obra_id") Obra obra;
    @ManyToOne(optional=false) @JoinColumn(name="usuario_id") Usuario usuario;
    @Column(nullable=false) boolean vigente=true;
    @Column(nullable=false) boolean puedePublicar;
    protected AccesoObra() {}
    public Long getId(){return id;}
    public Usuario getUsuario(){return usuario;}
    public boolean isVigente(){return vigente;}
    public boolean isPuedePublicar(){return puedePublicar;}
}
