package cr.fezu.obraflow.comun;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {
    @GetMapping("/login")
    public String login() { return "login"; }
    @GetMapping("/")
    public String inicio(Authentication auth, Model model) {
        model.addAttribute("usuario", auth.getName());
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        model.addAttribute("admin", admin);
        model.addAttribute("rol", auth.getAuthorities().stream().findFirst()
            .map(a -> a.getAuthority().replaceFirst("ROLE_", "").replace('_', ' ')).orElse(""));
        return "inicio";
    }
}
