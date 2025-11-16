package br.com.java.analisefraude.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transacoes")
@Getter
@Setter
public class Transacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "conta_origem_id")
    private Conta contaOrigem;

    private BigDecimal valor;
    private String chavePixDestino;
    private Instant dataTransacao;
    private String status; // "APROVADA", "SUSPEITA", "REJEITADA"

    @OneToOne(mappedBy = "transacao", cascade = CascadeType.ALL)
    private AnaliseFraude analise;
}
