package py.gov.mitic.antsv.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Configuracion de seguridad: API sin estado, autenticacion por JWT.
 *
 * <p>Las rutas publicas se declaran con {@code permitAll()} dentro de la cadena y no
 * con {@code WebSecurityCustomizer.ignoring()}. La diferencia importa: {@code ignoring()}
 * saca la ruta de la cadena de filtros por completo, con lo cual tampoco pasa por CORS
 * ni por las cabeceras de seguridad, y si algun dia esa ruta necesita leer el usuario
 * autenticado (por ejemplo un endpoint que acepta token opcional) no lo va a tener.</p>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final PuntoEntradaNoAutorizado puntoEntradaNoAutorizado;
    private final ManejadorAccesoDenegado manejadorAccesoDenegado;

    @Value("${antsv.security.public-paths}")
    private String[] rutasPublicas;

    @Value("${antsv.security.cors.allowed-origins}")
    private String[] origenesPermitidos;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(eh -> eh
                        .authenticationEntryPoint(puntoEntradaNoAutorizado)
                        .accessDeniedHandler(manejadorAccesoDenegado))
                .authorizeHttpRequests(auth -> auth
                        // preflight de CORS
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // login, refresh y demas rutas abiertas (antsv.security.public-paths)
                        .requestMatchers(rutasPublicas).permitAll()
                        // documentacion
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**",
                                "/webjars/**").permitAll()
                        // el resto exige token valido; el permiso fino va por @PreAuthorize
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Toma el {@code AuthenticationManager} que Spring arma solo a partir del
     * {@link UsuarioDetallesService} y del {@link PasswordEncoder} publicados como beans.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration)
            throws Exception {
        return configuration.getAuthenticationManager();
    }

    /**
     * CORS para la cadena de seguridad. Si esta configurado aca, hay que sacar el
     * {@code addCorsMappings} de {@code WebMvcConfig} para no tener dos definiciones.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
		// Convertimos el array de propiedades a una lista mutable
        java.util.List<String> origins = new java.util.ArrayList<>(Arrays.asList(origenesPermitidos));
        
        // Agregamos soporte para cualquier túnel de ngrok y localtunnel en desarrollo
        origins.add("https://*.ngrok-free.dev");
        origins.add("https://*.loca.lt");
		
        CorsConfiguration config = new CorsConfiguration();
		config.setAllowedOriginPatterns(origins); 
        //config.setAllowedOrigins(Arrays.asList(origins)); // origenesPermitidos
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Authorization", "Content-Disposition"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
