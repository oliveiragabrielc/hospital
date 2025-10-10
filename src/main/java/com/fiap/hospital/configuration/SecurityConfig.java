// package com.fiap.hospital.configuration;

// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.security.config.annotation.web.builders.HttpSecurity;
// import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
// import org.springframework.security.web.SecurityFilterChain;

// @Configuration
// @EnableWebSecurity
// public class SecurityConfig {

//     @Bean
//     public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//         http.authorizeHttpRequests(custom -> {
//             custom.requestMatchers("/public").permitAll();
//             custom.requestMatchers("/logout").permitAll();
//             custom.anyRequest().authenticated();
//         });
//         return http.build();
//     }

// }
