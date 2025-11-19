package br.com.java.analisefraude.service;

import br.com.java.analisefraude.controller.dto.PixRequestDTO;
import br.com.java.analisefraude.controller.dto.SensorDataDTO;
import br.com.java.analisefraude.model.AnaliseFraude;
import br.com.java.analisefraude.model.Sessao;
import br.com.java.analisefraude.model.Transacao;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class AnaliseFraudeService {

    public AnaliseFraude analisar(Sessao sessao, PixRequestDTO request, Transacao transacao) {

        List<String> alertas = new ArrayList<>();
        String resultado = "APROVADA";

        // 1. Cálculo do Tempo
        Long tempoLoginAtePixMs = 0L;
        if (sessao.getDataInicioFluxoPix() != null) {
            tempoLoginAtePixMs = Duration.between(sessao.getDataLogin(), sessao.getDataInicioFluxoPix()).toMillis();
        } else {
            // Se o usuário foi direto pra transação sem passar pela home (?), outro alerta.
            tempoLoginAtePixMs = Duration.between(sessao.getDataLogin(), Instant.now()).toMillis();
            alertas.add("FLUXO_INCOMPLETO");
        }

        // --- MOTOR DE REGRAS ---

        // REGRA 1: Velocidade Humana
        if (tempoLoginAtePixMs < 3000) { // Menos de 3 segundos do login ao PIX
            alertas.add("VELOCIDADE_NAVEGACAO_SUSPEITA");
        }

        // REGRA 2: Login e Valor
        if ("senha".equals(sessao.getMetodoLogin()) && request.valor().compareTo(new BigDecimal("1000")) > 0) {
            alertas.add("VALOR_ALTO_SEM_BIOMETRIA");
        }

        // REGRA 3: Celular na Mesa (Fraude de Mão Fantasma em PC ou celular deitado)
        SensorDataDTO sensores = request.dadosSensor();
        // Celular deitado: Z ~= 9.8, Y ~= 0
        boolean deitado = Math.abs(sensores.acelerometroZ()) > 9.0 && Math.abs(sensores.acelerometroY()) < 1.0;
        if (deitado && request.valor().compareTo(new BigDecimal("500")) > 0) {
            alertas.add("POSICAO_INCOMUM_PARA_VALOR_ALTO");
        }

        // REGRA 4: Emulador/Bot
        boolean parado = sensores.acelerometroX() == 0 && sensores.acelerometroY() == 0 && sensores.acelerometroZ() == 0;
        if (parado) {
            alertas.add("MOVIMENTO_NULO_SUSPEITO_DE_BOT");
        }

        // REGRA 5: Conta Laranja (Poucos Contatos)
        Integer contagem = request.contagemContatos();
        if (contagem != null && contagem < 50) {
            alertas.add("CONTA_LARANJA_POUCOS_CONTATOS");
        }

        // --- DECISÃO FINAL ---
        if (!alertas.isEmpty()) {
            resultado = "SUSPEITA";
        }

        // --- MONTAGEM DA ANÁLISE ---
        AnaliseFraude analise = new AnaliseFraude();
        analise.setSessao(sessao);
        analise.setTransacao(transacao);
        analise.setResultado(resultado);
        analise.setRegrasDisparadas(String.join(",", alertas));
        analise.setTempoLoginAtePixMs(tempoLoginAtePixMs);
        analise.setAcelerometroX(sensores.acelerometroX());
        analise.setAcelerometroY(sensores.acelerometroY());
        analise.setAcelerometroZ(sensores.acelerometroZ());
        analise.setAcelerometroZ(sensores.acelerometroZ());
        analise.setContagemContatos(contagem);

        return analise; // Será salvo pelo TransacaoService
    }
}
