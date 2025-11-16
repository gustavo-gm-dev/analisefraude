package br.com.java.analisefraude.repository;

import br.com.java.analisefraude.model.Sessao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SessaoRepository extends JpaRepository<Sessao, Long> {
    Optional<Sessao> findByToken(String token); // Essencial para validar a sessão
}
