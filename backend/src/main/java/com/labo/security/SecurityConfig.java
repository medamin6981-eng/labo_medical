package com.labo.security;

import com.labo.common.LaboProperties;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * M1 – Sécurité.
 *  - API sans session : chaque requête porte « Authorization: Bearer <jeton> ».
 *  - Le jeton JWT (HS256) contient l'id de l'utilisateur (sub) et son rôle (role).
 *  - Les droits fins sont posés sur chaque route avec @PreAuthorize (classe Droits).
 *  - Angular masque les écrans, mais c'est ICI que les droits sont vérifiés.
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final LaboProperties props;

    public SecurityConfig(LaboProperties props) {
        this.props = props;
    }

    @Bean
    public SecurityFilterChain chaineDeSecurite(HttpSecurity http) throws Exception {
        http
                .csrf(c -> c.disable())   // API REST sans cookie de session : pas de CSRF
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/auth/login").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(o -> o
                        .jwt(j -> j.jwtAuthenticationConverter(convertisseurRoles()))
                        .authenticationEntryPoint((req, rep, ex) ->
                                ecrireErreur(rep, HttpServletResponse.SC_UNAUTHORIZED, "Session expirée ou invalide : reconnectez-vous.")))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, rep, ex) ->
                                ecrireErreur(rep, HttpServletResponse.SC_UNAUTHORIZED, "Authentification requise."))
                        .accessDeniedHandler((req, rep, ex) ->
                                ecrireErreur(rep, HttpServletResponse.SC_FORBIDDEN, "Accès refusé : votre rôle ne permet pas cette action.")));
        return http.build();
    }

    /** Le claim « role » (ex. "BIOLOGISTE") devient l'autorité ROLE_BIOLOGISTE. */
    private JwtAuthenticationConverter convertisseurRoles() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("role");
        roles.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter conv = new JwtAuthenticationConverter();
        conv.setJwtGrantedAuthoritiesConverter(roles);
        return conv;
    }

    private SecretKey cle() {
        return new SecretKeySpec(props.jwt().secret().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(new ImmutableSecret<>(cle()));
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(cle()).macAlgorithm(MacAlgorithm.HS256).build();
    }

    /** Les mots de passe sont hachés en BCrypt (colonne mot_de_passe_hash). */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Autorise le front Angular (http://localhost:4200 par défaut). */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration c = new CorsConfiguration();
        c.setAllowedOrigins(props.cors().origines());
        c.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        c.setAllowedHeaders(List.of("*"));
        c.setExposedHeaders(List.of("Content-Disposition"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", c);
        return source;
    }

    private static void ecrireErreur(HttpServletResponse rep, int statut, String message) throws IOException {
        rep.setStatus(statut);
        rep.setContentType(MediaType.APPLICATION_JSON_VALUE);
        rep.setCharacterEncoding("UTF-8");
        rep.getWriter().write("{\"message\":\"" + message.replace("\"", "'") + "\"}");
    }
}
