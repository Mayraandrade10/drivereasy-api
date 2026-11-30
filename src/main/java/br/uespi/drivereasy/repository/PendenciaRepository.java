package br.uespi.drivereasy.repository;
import br.uespi.drivereasy.model.Pendencia;
import br.uespi.drivereasy.model.enums.StatusPendencia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PendenciaRepository extends JpaRepository<Pendencia, Long> {
    List<Pendencia> findByStatus(StatusPendencia status);
}
