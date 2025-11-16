package br.com.java.analisefraude.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "sessoes")
@Getter
@Setter
public class Sessao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @Column(unique = true)
    private String token; // Usaremos um UUID simples para o protótipo
    private Instant dataLogin;
    private String metodoLogin; // "senha" ou "biometria"
    private Instant dataInicioFluxoPix; // Hora que clicou em "Área PIX"

}