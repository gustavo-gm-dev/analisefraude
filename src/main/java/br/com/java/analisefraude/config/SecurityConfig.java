package br.com.java.analisefraude.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. Desabilita o CSRF, pois não usaremos sessions (é uma API stateless)
                .csrf(csrf -> csrf.disable())

                // 2. Não cria sessões de usuário (stateless)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 3. Define as regras de autorização
                .authorizeHttpRequests(authorize -> authorize
                        // Permite acesso público a todos os endpoints de login
                        .requestMatchers("/auth/**").permitAll()

                        // Permite acesso público a todos os endpoints do /api/clientes (para testar o CRUD)
                        .requestMatchers("/api/clientes/**").permitAll()

                        // Permite acesso público a todos os endpoints do /api/pix (para testar o fluxo)
                        .requestMatchers("/api/pix/**").permitAll()

                        // (Opcional) Libera o console do H2, se estiver usando
                        // .requestMatchers("/h2-console/**").permitAll()

                        // Exige autenticação para qualquer outra requisição
                        .anyRequest().authenticated()
                );

        return http.build();
    }
}
