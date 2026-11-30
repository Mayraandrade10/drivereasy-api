package br.uespi.drivereasy.controller;

import br.uespi.drivereasy.model.*;
import br.uespi.drivereasy.model.enums.*;
import br.uespi.drivereasy.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DriveEasyController {

    private final UsuarioRepository usuarioRepo;
    private final ClienteRepository clienteRepo;
    private final VeiculoRepository veiculoRepo;
    private final LocacaoRepository locacaoRepo;
    private final PendenciaRepository pendenciaRepo;

    // --- AUTENTICAÇÃO (Cadastro e Login) ---
    public record LoginRequest(String email, String senha) {}

    @PostMapping("/auth/cadastro")
    public ResponseEntity<?> cadastrarUsuario(@RequestBody Usuario usuario) {
        if (usuarioRepo.existsByEmail(usuario.getEmail())) {
            return ResponseEntity.badRequest().body(Map.of("erro", "E-mail já cadastrado."));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioRepo.save(usuario));
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        return usuarioRepo.findByEmailAndSenha(req.email(), req.senha())
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(Map.of("id", u.getId(), "nome", u.getNome(), "email", u.getEmail())))
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("erro", "E-mail ou senha inválidos.")));
    }

    // --- DASHBOARD ---
    @GetMapping("/dashboard")
    public Map<String, Object> getDashboard() {
        List<Pendencia> pendentes = pendenciaRepo.findByStatus(StatusPendencia.PENDENTE);
        BigDecimal totalPendente = pendentes.stream()
                .map(Pendencia::getValorDevido)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("veiculosDisponiveis", veiculoRepo.countByStatus(StatusVeiculo.DISPONIVEL));
        resp.put("locacoesAtivas", locacaoRepo.countByAtivaTrue());
        resp.put("totalPendencias", totalPendente);
        resp.put("frota", veiculoRepo.findAll());
        resp.put("locacoesEmAndamento", locacaoRepo.findByAtivaTrue());
        return resp;
    }

    // --- CLIENTES ---
    @GetMapping("/clientes")
    public List<Cliente> listarClientes(@RequestParam(required = false) String busca) {
        if (busca != null && !busca.isBlank()) {
            return clienteRepo.findByNomeContainingIgnoreCaseOrCpfContaining(busca, busca);
        }
        return clienteRepo.findAll();
    }

    @PostMapping("/clientes")
    public ResponseEntity<Cliente> criarCliente(@RequestBody Cliente cliente) {
        cliente.setStatus(StatusCliente.REGULAR);
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteRepo.save(cliente));
    }

    // --- VEÍCULOS ---
    @GetMapping("/veiculos")
    public List<Veiculo> listarVeiculos(@RequestParam(required = false) String busca,
                                        @RequestParam(required = false) StatusVeiculo status) {
        if (status != null) return veiculoRepo.findByStatus(status);
        if (busca != null && !busca.isBlank()) {
            return veiculoRepo.findByMarcaModeloContainingIgnoreCaseOrPlacaContainingIgnoreCase(busca, busca);
        }
        return veiculoRepo.findAll();
    }

    @PostMapping("/veiculos")
    public ResponseEntity<Veiculo> criarVeiculo(@RequestBody Veiculo veiculo) {
        veiculo.setStatus(StatusVeiculo.DISPONIVEL);
        return ResponseEntity.status(HttpStatus.CREATED).body(veiculoRepo.save(veiculo));
    }

    @PutMapping("/veiculos/{id}")
    public ResponseEntity<Veiculo> atualizarVeiculo(@PathVariable Long id, @RequestBody Veiculo dados) {
        return veiculoRepo.findById(id).map(v -> {
            v.setMarcaModelo(dados.getMarcaModelo());
            v.setPlaca(dados.getPlaca());
            v.setCategoria(dados.getCategoria());
            v.setValorDiaria(dados.getValorDiaria());
            if (dados.getStatus() != null) v.setStatus(dados.getStatus());
            return ResponseEntity.ok(veiculoRepo.save(v));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/veiculos/{id}")
    public ResponseEntity<Void> deletarVeiculo(@PathVariable Long id) {
        if (!veiculoRepo.existsById(id)) return ResponseEntity.notFound().build();
        veiculoRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // --- LOCAÇÕES ---
    public record NovaLocacaoRequest(Long clienteId, Long veiculoId, LocalDate dataInicio, LocalDate dataDevolucao) {}

    @PostMapping("/locacoes")
    public ResponseEntity<?> criarLocacao(@RequestBody NovaLocacaoRequest req) {
        Cliente cliente = clienteRepo.findById(req.clienteId()).orElseThrow();
        Veiculo veiculo = veiculoRepo.findById(req.veiculoId()).orElseThrow();

        if (veiculo.getStatus() != StatusVeiculo.DISPONIVEL) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Veículo não está disponível."));
        }

        long dias = Math.max(1, ChronoUnit.DAYS.between(req.dataInicio(), req.dataDevolucao()));
        BigDecimal total = veiculo.getValorDiaria().multiply(BigDecimal.valueOf(dias));

        veiculo.setStatus(StatusVeiculo.ALUGADO);
        veiculoRepo.save(veiculo);

        Locacao locacao = new Locacao(null, cliente, veiculo, req.dataInicio(), req.dataDevolucao(), total, true);
        return ResponseEntity.status(HttpStatus.CREATED).body(locacaoRepo.save(locacao));
    }

    @PatchMapping("/locacoes/{id}/finalizar")
    public ResponseEntity<Locacao> finalizarLocacao(@PathVariable Long id) {
        return locacaoRepo.findById(id).map(loc -> {
            loc.setAtiva(false);
            Veiculo v = loc.getVeiculo();
            v.setStatus(StatusVeiculo.DISPONIVEL);
            veiculoRepo.save(v);
            return ResponseEntity.ok(locacaoRepo.save(loc));
        }).orElse(ResponseEntity.notFound().build());
    }

    // --- PENDÊNCIAS ---
    @GetMapping("/pendencias")
    public Map<String, Object> listarPendencias() {
        List<Pendencia> pendentes = pendenciaRepo.findByStatus(StatusPendencia.PENDENTE);
        BigDecimal total = pendentes.stream().map(Pendencia::getValorDevido).reduce(BigDecimal.ZERO, BigDecimal::add);
        long clientesEmAtraso = pendentes.stream().map(p -> p.getLocacao().getCliente().getId()).distinct().count();

        return Map.of(
                "totalPendente", total,
                "clientesEmAtraso", clientesEmAtraso,
                "lista", pendentes
        );
    }

    @PatchMapping("/pendencias/{id}/quitar")
    public ResponseEntity<Pendencia> quitarPendencia(@PathVariable Long id) {
        return pendenciaRepo.findById(id).map(p -> {
            p.setStatus(StatusPendencia.PAGO);
            Cliente c = p.getLocacao().getCliente();
            c.setStatus(StatusCliente.REGULAR);
            clienteRepo.save(c);
            return ResponseEntity.ok(pendenciaRepo.save(p));
        }).orElse(ResponseEntity.notFound().build());
    }
}