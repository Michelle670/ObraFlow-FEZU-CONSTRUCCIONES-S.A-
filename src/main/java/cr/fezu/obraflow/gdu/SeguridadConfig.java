package cr.fezu.obraflow.gdu;

import jakarta.servlet.DispatcherType;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SeguridadConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new Argon2PasswordEncoder(16, 32, 1, 19456, 2);
    }
    @Bean
    UserDetailsService userDetailsService(UsuarioRepository repo) {
        return username -> repo.findByUsername(UsuarioService.normalizar(username))
            .map(u -> User.withUsername(u.getUsername()).password(u.passwordHash())
                .roles(u.getRol().name()).disabled(!u.isActivo())
                .accountLocked(u.isBloqueado()).build())
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, UsuarioRepository repo) throws Exception {
        http.authorizeHttpRequests(a -> a
            .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()
            .requestMatchers("/login", "/css/**", "/js/**", "/error").permitAll()
            .requestMatchers("/usuarios", "/usuarios/**").hasAnyRole("ADMIN", "PROPIETARIO")
            .requestMatchers("/mi-cuenta").authenticated()
            .requestMatchers("/modelos-ia", "/modelos-ia/**").hasAnyRole("ADMIN", "PROPIETARIO")
            .requestMatchers("/portal", "/portal/**").hasRole("CLIENTE")
            .requestMatchers("/obras", "/obras/**", "/tickets", "/kanban", "/personal", "/materiales", "/riesgos").hasAnyRole("PROPIETARIO", "JEFE_OBRA")
            .requestMatchers("/").authenticated()
            .anyRequest().denyAll())
            .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/", true)
                .failureUrl("/login?error").permitAll())
            .logout(l -> l.logoutSuccessUrl("/login?logout").permitAll());
        http.addFilterBefore(new VigenciaSesionFilter(repo), org.springframework.security.web.access.intercept.AuthorizationFilter.class);
        return http.build();
    }
    @Bean
    ApplicationRunner administradorInicial(UsuarioRepository repo, UsuarioService service, Environment env) {
        return args -> {
            String clave = env.getProperty("OBRAFLOW_ADMIN_PASSWORD", "");
            if (!clave.isBlank() && !repo.existsByUsername("admin")) {
                service.registrar("admin", "Administrador de ObraFlow", clave, Rol.ADMIN);
            }
        };
    }
}
