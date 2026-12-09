package cr.fezu.obraflow.gdu;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;
public class VigenciaSesionFilter extends OncePerRequestFilter {
 private final UsuarioRepository repo;
 public VigenciaSesionFilter(UsuarioRepository repo){this.repo=repo;}
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
  Authentication a=SecurityContextHolder.getContext().getAuthentication();
  if(a!=null&&a.isAuthenticated()&&!(a instanceof AnonymousAuthenticationToken)&&!req.getServletPath().startsWith("/css/")&&!req.getServletPath().startsWith("/js/")){
   boolean valida=repo.findByUsername(a.getName()).filter(x->x.isActivo()&&!x.isBloqueado()&&a.getAuthorities().stream().anyMatch(r->r.getAuthority().equals("ROLE_"+x.getRol().name()))).isPresent();
   if(!valida){new SecurityContextLogoutHandler().logout(req,res,a);res.sendRedirect(req.getContextPath()+"/login?logout");return;}
  }chain.doFilter(req,res);
 }
}
