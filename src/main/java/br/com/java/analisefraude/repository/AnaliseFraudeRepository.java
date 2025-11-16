package br.com.java.analisefraude.repository;

import br.com.java.analisefraude.model.AnaliseFraude;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnaliseFraudeRepository extends JpaRepository<AnaliseFraude, Long> {
}
