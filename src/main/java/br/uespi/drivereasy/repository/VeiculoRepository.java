package br.uespi.drivereasy.repository;
import br.uespi.drivereasy.model.Veiculo;
import br.uespi.drivereasy.model.enums.StatusVeiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {
    List<Veiculo> findByStatus(StatusVeiculo status);
    List<Veiculo> findByMarcaModeloContainingIgnoreCaseOrPlacaContainingIgnoreCase(String modelo, String placa);
    long countByStatus(StatusVeiculo status);
}
