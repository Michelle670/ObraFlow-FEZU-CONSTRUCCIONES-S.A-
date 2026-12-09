package cr.fezu.obraflow.cor;

import jakarta.persistence.*;
@Entity @Table(name="etapas",uniqueConstraints=@UniqueConstraint(columnNames={"obra_id","orden"}))
public class Etapa {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @ManyToOne(optional=false) @JoinColumn(name="obra_id") Obra obra;
    @Column(nullable=false,length=100) String nombre;
    @Column(length=200) String descripcion;
    @Column(nullable=false) int orden;
    protected Etapa() {}
    public Long getId(){return id;}
    public String getNombre(){return nombre;}
    public String getDescripcion(){return descripcion;}
    public int getOrden(){return orden;}
}
