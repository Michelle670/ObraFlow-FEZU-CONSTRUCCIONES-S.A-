package cr.fezu.obraflow.gdu;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 100)
    private String username;
    @Column(nullable = false, length = 120)
    private String nombre;
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    private Rol rol;
    @Column(nullable = false)
    private boolean activo = true;
    @Column(nullable = false)
    private boolean bloqueado = false;
    @Column(length=200) private String motivoBloqueo;
    @Column(length=200) private String motivoActividad;
    protected Usuario() {}
    void nombre(String n){nombre=n;}
    void actividad(boolean v,String motivo){activo=v;motivoActividad=motivo;}
    void bloqueo(boolean v,String motivo){bloqueado=v;motivoBloqueo=motivo;}
    void clave(String hash){passwordHash=hash;}
    public String getMotivoBloqueo(){return motivoBloqueo;}
    public String getMotivoActividad(){return motivoActividad;}

    public Usuario(String username, String nombre, String passwordHash, Rol rol) {
        this.username = username;
        this.nombre = nombre;
        this.passwordHash = passwordHash;
        this.rol = rol;
    }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getNombre() { return nombre; }
    public Rol getRol() { return rol; }
    String passwordHash() { return passwordHash; }
    public boolean isActivo() { return activo; }
    public boolean isBloqueado() { return bloqueado; }
}
