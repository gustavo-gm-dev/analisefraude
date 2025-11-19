package br.com.java.analisefraude.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "analises_fraude")
@Getter
@Setter
public class AnaliseFraude {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "transacao_id")
    private Transacao transacao;

    @ManyToOne
    @JoinColumn(name = "sessao_id")
    private Sessao sessao;

    private String resultado; // "APROVADA", "SUSPEITA"
    private String regrasDisparadas; // Ex: "VELOCIDADE_ALTA,POSICAO_INCOMUM"
    private Long tempoLoginAtePixMs;

    // Dados dos sensores coletados no momento da transação
    private Double acelerometroX;
    private Double acelerometroY;
    private Double acelerometroZ;

    @Column(name = "contagem_contatos")
    private Integer contagemContatos;
}
