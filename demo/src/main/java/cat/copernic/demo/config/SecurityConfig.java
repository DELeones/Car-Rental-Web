package cat.copernic.demo.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import cat.copernic.demo.service.UsuariDetailsService;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityConfig {

    @Autowired
    private UsuariDetailsService usuariDetailsService;

    //---------------------------- PASSWORD ENCODER ----------------------------
    // Bean per codificar contrasenyes amb BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() { // Ha de coincidir amb el que fas servir al registre
        return new BCryptPasswordEncoder();
    }


    //---------------------------- CONFIGURACIÓ DE SEGURETAT ----------------------------
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable()) // Desactivem CSRF només per facilitar proves (NO definitiu)

            //---------------------------- AUTORITZACIÓ DE RUTES ----------------------------
            .authorizeHttpRequests(auth -> auth
                
                // Recursos estàtics i pàgines públiques
                .requestMatchers(
                        "/registre",
                        "/login",
                        "/css/**",
                        "/js/**",
                        "/img/**"
                ).permitAll()

                // Qualsevol altra ruta també permesa (temporal)
                .anyRequest().permitAll()
            )

            //---------------------------- LOGIN AMB FORMULARI ----------------------------
            .formLogin(form -> form
                
                // Ruta de la pàgina de login (GET)
                .loginPage("/login")

                // Ruta on Spring Security processa el login (POST)
                .loginProcessingUrl("/login")

                    // Redirecció després de login correcte (temporal)
                .defaultSuccessUrl("/home-temp", true)

                // Redirecció si el login falla
                .failureUrl("/login?error=true")

                // Permetem accedir al formulari de login
                .permitAll()
            )

            //---------------------------- LOGOUT (TEMPORAL) ----------------------------
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
            )

            //---------------------------- ASSIGNEM EL SERVEI D'USUARIS ----------------------------
            // Ara Spring Security utilitzarà el teu UsuariDetailsService per autenticar
            .userDetailsService(usuariDetailsService);

        return http.build();
    }
}