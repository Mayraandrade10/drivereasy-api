package br.uespi.drivereasy.repository;
import br.uespi.drivereasy.model.Locacao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LocacaoRepository extends JpaRepository<Locacao, Long> {
    long countByAtivaTrue();
    List<Locacao> findByAtivaTrue();
}
