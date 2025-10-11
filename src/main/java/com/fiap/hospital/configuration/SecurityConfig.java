package com.fiap.hospital.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import com.fiap.hospital.service.UsuarioService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UsuarioService usuarioService;

    public SecurityConfig(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

// Lista de caminhos que não exigem autenticação  
    private static final String[] PUBLIC_MATCHERS = {  
        "/h2-console/**", // Adicionado para o H2 Console  
        "/v3/api-docs/**", // Swagger UI  
        "/swagger-ui/**",  // Swagger UI  
        "/swagger-ui.html" // Swagger UI  
    };  
  
    @Bean  
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {  
        http  
            .csrf(csrf -> csrf  
                .ignoringRequestMatchers(AntPathRequestMatcher.antMatcher("/h2-console/**")) // Desativa CSRF para H2 Console  
                .disable() // Desativa CSRF para facilitar testes com H2/REST (geralmente não recomendado em produção)  
            )  
            .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.sameOrigin())) // Permite que o H2 Console seja exibido em um frame  
            .authorizeHttpRequests(auth -> auth  
                .requestMatchers(PUBLIC_MATCHERS).permitAll() // Permite acesso público aos caminhos definidos  
                .requestMatchers("/agendamentos/editar").hasRole("MEDICO")  
                .requestMatchers("/agendamentos/agendar").hasRole("ENFERMEIRO")  
                .requestMatchers("/agendamentos/cancelar").hasAnyRole("MEDICO", "ENFERMEIRO")  
                .requestMatchers("/agendamentos/historico").hasAnyRole("MEDICO", "ENFERMEIRO", "PACIENTE")  
                .anyRequest().authenticated()  
            )  
            .httpBasic(Customizer.withDefaults()) // Autenticação básica  
            .sessionManagement(session -> session  
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)  
            );  
  
        return http.build();  
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(usuarioService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
