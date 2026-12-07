package ru.netology.datajpa.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Настройка безопасности.
 *
 * @EnableMethodSecurity включает проверку прав на уровне методов
 * (в Spring Security 6 заменяет устаревшую @EnableGlobalMethodSecurity):
 * prePostEnabled = true  — @PreAuthorize / @PostAuthorize (включено по умолчанию)
 * securedEnabled = true  — @Secured (аннотация Spring)
 * jsr250Enabled  = true  — @RolesAllowed (стандартная аннотация Jakarta)
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true, jsr250Enabled = true)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Правила доступа на уровне URL
                .authorizeHttpRequests(auth -> auth
                        // Открыт всем, без авторизации
                        .requestMatchers(HttpMethod.GET, "/persons/by-city").permitAll()
                        // Все остальные — только после входа
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form.defaultSuccessUrl("/persons"))
                .httpBasic(Customizer.withDefaults())
                // CSRF-защита отключена, чтобы POST/PUT/DELETE работали из Postman.
                .csrf(csrf -> csrf.disable());
        return http.build();
    }


    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        return new InMemoryUserDetailsManager(
                // только чтение
                User.withUsername("reader")
                        .password(passwordEncoder.encode("reader"))
                        .roles("READ")
                        .build(),
                // чтение и запись
                User.withUsername("writer")
                        .password(passwordEncoder.encode("writer"))
                        .roles("READ", "WRITE")
                        .build(),
                // только удаление
                User.withUsername("deleter")
                        .password(passwordEncoder.encode("deleter"))
                        .roles("DELETE")
                        .build(),
                // все роли
                User.withUsername("admin")
                        .password(passwordEncoder.encode("admin"))
                        .roles("READ", "WRITE", "DELETE")
                        .build()
        );
    }

    // Пароли хранятся не открытым текстом, а в виде хеша BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
