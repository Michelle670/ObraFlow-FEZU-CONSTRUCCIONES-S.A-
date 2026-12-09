package cr.fezu.obraflow.cor;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface EtapaRepository extends JpaRepository<Etapa,Long> {
    List<Etapa> findByObra_IdOrderByOrdenAsc(Long obra);
    boolean existsByObra_IdAndOrden(Long obra,int orden);
}
