package com.dgi.gestionfiscale.config;

import com.dgi.gestionfiscale.service.security.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// IMPORTATIONS POUR CORS
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;
    private final JwtAuthenticationFilter jwtAuthFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(customUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    // Expose l'AuthenticationManager pour l'utiliser dans votre contrôleur d'authentification
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable) // Désactiver CSRF pour les API REST
                .cors(cors -> cors.configurationSource(corsConfigurationSource())) //POUR ACTIVER CORS
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() // Autorise toutes les requêtes OPTIONS (preflight)

                        // --- 1. Règles d'authentification ---

                        // Authentification et Enregistrement JWT (publics)
                        .requestMatchers("/api/auth/authenticate").permitAll()
                        .requestMatchers("/api/auth/register").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()

                        // --- 2. Règles d'accès pour SUPER_ADMIN uniquement ---

                        // Gestion des Rôles (SUPER_ADMIN seulement)
                        .requestMatchers("/api/admin/roles/**").hasRole("SUPER_ADMIN")

                        // Gestion des ApprovalLogs (SUPER_ADMIN)
                        .requestMatchers("/api/admin/approval-logs/**").hasRole("SUPER_ADMIN")

                        // --- 3. Règles d'accès pour ADMIN et SUPER_ADMIN ---

                        // Gestion des Utilisateurs (ADMIN et SUPER_ADMIN)
                        .requestMatchers("/api/admin/users/**").hasAnyRole("ADMIN", "SUPER_ADMIN")

                        // Gestion des Contribuables (ADMIN et SUPER_ADMIN)
                        .requestMatchers("/api/admin/tax-payers/**").hasAnyRole("ADMIN", "SUPER_ADMIN")

                        // Changements de Règles Fiscales (ADMIN et SUPER_ADMIN)
                        .requestMatchers("/api/taxrulechange/tax-rule-changes/**").hasAnyRole("ADMIN", "SUPER_ADMIN")

                        // Gestion des tâches d'admin (ADMIN et SUPER_ADMIN)
                        .requestMatchers("/api/admin/admin-tasks/**").hasAnyRole("ADMIN", "SUPER_ADMIN")

                        // Modification/Création/Suppression des types, périodes, statuts, types de paiement (ADMIN et SUPER_ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/common/**").hasAnyRole("ADMIN", "SUPER_ADMIN") // Utiliser POST, PUT, DELETE directement après le 'static import'
                        .requestMatchers(HttpMethod.PUT, "/api/common/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/common/**").hasAnyRole("ADMIN", "SUPER_ADMIN")

                        // Modification/Création/Suppression des résultats de calcul (ADMIN et SUPER_ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/taxcalculation/tax-calculation-results/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/taxcalculation/tax-calculation-results/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/taxcalculation/tax-calculation-results/**").hasAnyRole("ADMIN", "SUPER_ADMIN")

                        // Modification/Création/Suppression des avis d'imposition (ADMIN et SUPER_ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/assessment/assessments/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/assessment/assessments/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/assessment/assessments/**").hasAnyRole("ADMIN", "SUPER_ADMIN")

                        // Modification/Suppression des paiements (ADMIN et SUPER_ADMIN)
                        .requestMatchers(HttpMethod.PUT, "/api/assessment/payments/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/assessment/payments/**").hasAnyRole("ADMIN", "SUPER_ADMIN")


                        // --- 4. Règles pour tout utilisateur AUTHENTIFIÉ (souvent pour la lecture ou les propres données) ---

                        .requestMatchers("/api/users/me").authenticated() // L'utilisateur peut accéder à ses propres infos (GET, PUT)
                        .requestMatchers(HttpMethod.PATCH, "/api/users/me/change-password").authenticated() // L'utilisateur peut changer son mdp

                        // Lecture des types, périodes, statuts, types de paiement (tous authentifiés)
                        .requestMatchers(HttpMethod.GET, "/api/common/**").authenticated()

                        // Lecture des informations de contribuable (tous authentifiés pour leurs PROPRES informations)
                        .requestMatchers(HttpMethod.GET, "/api/admin/tax-payers/**").authenticated()

                        // Gestion des données de calcul fiscal (tous authentifiés pour leurs PROPRES données)
                        .requestMatchers("/api/taxcalculation/tax-calculation-data/**").authenticated()

                        // Consultation des résultats de calcul (tous authentifiés pour leurs PROPRES résultats)
                        .requestMatchers(HttpMethod.GET, "/api/taxcalculation/tax-calculation-results/**").authenticated()

                        // Consultation des avis d'imposition (tous authentifiés pour leurs PROPRES avis)
                        .requestMatchers(HttpMethod.GET, "/api/assessment/assessments/**").authenticated()

                        // Création et consultation des paiements (tous authentifiés pour leurs PROPRES paiements)
                        .requestMatchers(HttpMethod.POST, "/api/assessment/payments").authenticated() // Pour créer un paiement
                        .requestMatchers(HttpMethod.GET, "/api/assessment/payments/**").authenticated() // Pour consulter ses paiements

                        // --- 5. Règles publiques (Permitted) ---

                        // Ressources statiques et documentation API
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**", "/favicon.ico").permitAll()
                        // Swagger UI et documentation API
                        .requestMatchers("/v2/api-docs", "/v3/api-docs", "/v3/api-docs/**", "/swagger-resources",
                                        "/swagger-resources/**", "/configuration/ui", "/configuration/security",
                                        "/swagger-ui/**", "/webjars/**", "/swagger-ui.html").permitAll()
                        // Console H2 (à désactiver ou supprimer en production !)
                        // .requestMatchers("/h2-console/**").permitAll()


                        // --- 6. Fallback : Toute autre requête non spécifiée nécessite une authentification ---
                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // Pas de session HTTP car JWT
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        // Si besoin de la console H2 pour le développement et présence de frames :
        // .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin));

        return http.build();
    }

    @Bean
    public UrlBasedCorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // Autorise les origines de votre frontend React. IMPORTANT : Adaptez pour la production !
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000", "http://127.0.0.1:3000"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")); // Autorise toutes les méthodes HTTP
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true); // Autorise l'envoi de cookies d'authentification
        configuration.setMaxAge(3600L); // Durée de mise en cache du preflight request en secondes

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); // Applique cette configuration CORS à tous les chemins
        return source;
    }
}