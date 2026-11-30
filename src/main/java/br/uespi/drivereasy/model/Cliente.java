package br.uespi.drivereasy.model;
import br.uespi.drivereasy.model.enums.StatusCliente;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor
public class Cliente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String nome;
    @Column(nullable = false, unique = true)
    private String cpf;
    private String telefone;
    @Enumerated(EnumType.STRING)
    private StatusCliente status = StatusCliente.REGULAR;
}
