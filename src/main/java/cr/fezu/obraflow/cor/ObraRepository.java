package cr.fezu.obraflow.cor;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ObraRepository extends JpaRepository<Obra,Long> {
    List<Obra> findAllByOrderByIdDesc();
}
