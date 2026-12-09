package cr.fezu.obraflow.gdu;

import java.util.Locale;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {
    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;
    public UsuarioService(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }
    public static String normalizar(String username) {
        return username.strip().toLowerCase(Locale.ROOT);
    }
    @Transactional(readOnly = true)
    public List<Usuario> listar() { return repo.findAllByOrderByUsernameAsc(); }
    @Transactional
    public void registrar(String username, String nombre, String password, Rol rol) {
        String u = normalizar(username);
        String n = nombre.strip();
        if (!u.matches("[a-z0-9._@+\\-]{3,100}"))
            throw new IllegalArgumentException("Usuario inválido: use de 3 a 100 caracteres permitidos.");
        if (n.isEmpty() || n.length() > 120)
            throw new IllegalArgumentException("El nombre debe tener entre 1 y 120 caracteres.");
        if (password.length() < 12 || password.length() > 128)
            throw new IllegalArgumentException("La contraseña debe tener entre 12 y 128 caracteres.");
        if (rol == null) throw new IllegalArgumentException("Seleccione un rol válido.");
        if (repo.existsByUsername(u)) throw new IllegalArgumentException("El usuario ya existe.");
        repo.saveAndFlush(new Usuario(u, n, encoder.encode(password), rol));
    }
}
