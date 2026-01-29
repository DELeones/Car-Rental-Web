package cat.copernic.demo.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import cat.copernic.demo.service.UsuariDetailsService;

@Configuration
public class SecurityConfig {

    @Autowired
    private UsuariDetailsService usuariDetailsService;

    //---------------------------- PASSWORD ENCODER ----------------------------
    // Bean per codificar contrasenyes amb BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    //---------------------------- CONFIGURACIÓ DE SEGURETAT ----------------------------
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            //---------------------------- CSRF ----------------------------
            // Desactivem CSRF només per facilitar proves (NO definitiu)
            .csrf(csrf -> csrf.disable())

            //---------------------------- AUTORITZACIÓ DE RUTES ----------------------------
            .authorizeHttpRequests(auth -> auth
                // ---------- RUTES PÚBLIQUES (Afegim tots els passos del registre) ----------
                .requestMatchers(
                    "/registre", 
                    "/validar-primer-pas", 
                    "/infoRegistre/**", 
                    "/finalitzarRegistre", 
                    "/esperaValidacio",
                    "/login", 
                    "/error",
                    "/"
        
                ).permitAll()

                .requestMatchers("/css/**", "/js/**", "/img/**").permitAll()
                // ---------- RUTES DE CLIENTS ----------
                // Això permet l'accés tant a la llista com a qualsevol sub-ruta
                .requestMatchers("/validarClients", "/validarClients/**").hasAnyRole("CLIENT", "AGENT", "ADMIN")

                // ---------- RUTES D'AGENTS ----------
                // Permeto que AGENT i ADMIN entrin a la gestió d'agents
                .requestMatchers("/gestioAgents/**").hasAnyRole("AGENT", "ADMIN")

                // ---------- RUTES OPERATIVES (FLOTA I LOGÍSTICA) ----------
                .requestMatchers("/incidencies/**", "/gestioVehicles/**", "/localitzacions/**").hasAnyRole("AGENT", "ADMIN")

                // ---------- RUTA DE RESERVES ----------
                .requestMatchers("/gestioReserves/**").hasAnyRole("CLIENT", "AGENT", "ADMIN")
                .requestMatchers("/reserves/confirmar").authenticated()

                // ---------- RESTA DE RUTES ----------
                .anyRequest().authenticated()
            )

            //---------------------------- LOGIN AMB FORMULARI ----------------------------
            .formLogin(form -> form

                // Ruta de la pàgina de login (GET)
                .loginPage("/login")
                
                // Ruta on Spring Security processa el login (POST)
                .loginProcessingUrl("/login")

                // Redirecció després de login correcte
                .defaultSuccessUrl("/", true)

                // Redirecció si el login falla
                .failureUrl("/login?error=true")

                // Permetem accedir al formulari de login
                .permitAll()
            )

            //---------------------------- LOGOUT ----------------------------
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
            )

            //---------------------------- PÀGINA D'ERROR 403 ----------------------------
            .exceptionHandling(exception -> exception
                .accessDeniedPage("/error-403")
            )

            //---------------------------- SERVEI D'USUARIS ----------------------------
            // Spring Security utilitzarà UsuariDetailsService per autenticar
            .userDetailsService(usuariDetailsService);

        return http.build();
    }
}