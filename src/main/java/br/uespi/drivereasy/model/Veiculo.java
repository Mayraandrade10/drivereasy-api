package br.uespi.drivereasy.model;
import br.uespi.drivereasy.model.enums.StatusVeiculo;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor
public class Veiculo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String marcaModelo;
    @Column(nullable = false, unique = true)
    private String placa;
    private String categoria;
    @Column(nullable = false)
    private BigDecimal valorDiaria;
    @Enumerated(EnumType.STRING)
    private StatusVeiculo status = StatusVeiculo.DISPONIVEL;
}
