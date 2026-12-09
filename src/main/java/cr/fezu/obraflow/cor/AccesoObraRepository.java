package cr.fezu.obraflow.cor;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AccesoObraRepository extends JpaRepository<AccesoObra,Long> {
    Optional<AccesoObra> findByObra_IdAndUsuario_Id(Long obra,Long usuario);
    boolean existsByObra_IdAndUsuario_IdAndVigenteTrue(Long obra,Long usuario);
    List<AccesoObra> findByObra_IdOrderByIdAsc(Long obra);
    List<AccesoObra> findByUsuario_IdAndVigenteTrue(Long usuario);
}
