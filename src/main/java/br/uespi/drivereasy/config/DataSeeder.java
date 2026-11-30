package br.uespi.drivereasy.config;

import br.uespi.drivereasy.model.*;
import br.uespi.drivereasy.model.enums.*;
import br.uespi.drivereasy.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final UsuarioRepository usuarioRepo;
    private final ClienteRepository clienteRepo;
    private final VeiculoRepository veiculoRepo;
    private final LocacaoRepository locacaoRepo;
    private final PendenciaRepository pendenciaRepo;

    @Override
    public void run(String... args) {
        usuarioRepo.save(new Usuario(null, "Bruno Nascimento", "admin@drivereasy.com", "123456"));

        Cliente c1 = clienteRepo.save(new Cliente(null, "Gedilson Souza", "123.456.789-01", "(86) 99911-3333", StatusCliente.PENDENTE));
        Cliente c2 = clienteRepo.save(new Cliente(null, "Roberto Alves", "234.567.890-02", "(86) 98822-4444", StatusCliente.REGULAR));

        Veiculo v1 = veiculoRepo.save(new Veiculo(null, "Chevrolet Onix Plus", "ABC-1234", "Sedan", new BigDecimal("150.00"), StatusVeiculo.DISPONIVEL));
        Veiculo v2 = veiculoRepo.save(new Veiculo(null, "Toyota Hilux", "DEF-5678", "Picape", new BigDecimal("280.00"), StatusVeiculo.DISPONIVEL));
        Veiculo v3 = veiculoRepo.save(new Veiculo(null, "Jeep Compass", "XYZ-9876", "SUV", new BigDecimal("220.00"), StatusVeiculo.ALUGADO));
        veiculoRepo.saveAll(List.of(v1, v2, v3));

        Locacao l1 = locacaoRepo.save(new Locacao(null, c1, v3, LocalDate.now().minusDays(9), LocalDate.now().plusDays(1), new BigDecimal("2200.00"), true));
        Locacao l2 = locacaoRepo.save(new Locacao(null, c1, v1, LocalDate.now().minusDays(8), LocalDate.now().minusDays(5), new BigDecimal("450.00"), false));

        pendenciaRepo.save(new Pendencia(null, l2, new BigDecimal("150.00"), LocalDate.now().minusDays(5), StatusPendencia.PENDENTE));
    }
}