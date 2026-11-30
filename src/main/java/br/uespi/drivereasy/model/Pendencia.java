package br.uespi.drivereasy.model;
import br.uespi.drivereasy.model.enums.StatusPendencia;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor
public class Pendencia {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Locacao locacao;
    @Column(nullable = false)
    private BigDecimal valorDevido;
    @Column(nullable = false)
    private LocalDate dataVencimento;
    @Enumerated(EnumType.STRING)
    private StatusPendencia status = StatusPendencia.PENDENTE;

    @Transient
    public long getDiasEmAtraso() {
        if (status == StatusPendencia.PAGO || dataVencimento.isAfter(LocalDate.now())) return 0;
        return ChronoUnit.DAYS.between(dataVencimento, LocalDate.now());
    }
}
