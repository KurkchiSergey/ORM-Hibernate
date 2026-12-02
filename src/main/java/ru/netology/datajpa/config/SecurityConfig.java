package ru.netology.datajpa.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Правила доступа к endpoint
                .authorizeHttpRequests(auth -> auth
                        // Открыт всем, без авторизации
                        .requestMatchers(HttpMethod.GET, "/persons/by-city").permitAll()
                        // Все остальные — только после входа
                        .anyRequest().authenticated()
                )

                .formLogin(form -> form.defaultSuccessUrl("/persons"))
                .httpBasic(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable());// Отключил защиту от CSRF для тестов в Postman

        return http.build();
    }

    // Пользователи хранятся в памяти приложения
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername("user")
                        .password(passwordEncoder.encode("password"))
                        .roles("USER")
                        .build(),
                User.withUsername("admin")
                        .password(passwordEncoder.encode("admin"))
                        .roles("ADMIN")
                        .build()
        );
    }

    // Пароли хранятся не открытым текстом, а в виде хеша BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
