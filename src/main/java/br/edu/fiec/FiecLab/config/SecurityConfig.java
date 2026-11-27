package br.edu.fiec.FiecLab.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestHeaderRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;


import java.util.List;


@Configuration
@EnableWebSecurity
public class SecurityConfig {


    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;
    private final OAuth2SuccessHandler oauth2SuccessHandler;




    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthFilter,
            AuthenticationProvider authenticationProvider,
            OAuth2SuccessHandler oauth2SuccessHandler
    ) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.authenticationProvider = authenticationProvider;
        this.oauth2SuccessHandler = oauth2SuccessHandler;
    }


    /**
     * Cadeia exclusiva do Actuator (health para o Kubernetes e métricas para o Prometheus).
     * Avaliada ANTES da cadeia principal (@Order(1)), sem OAuth2 nem JWT.
     * Qualquer outro endpoint do actuator é bloqueado.
     */
    @Bean
    @Order(1)
    public SecurityFilterChain actuatorSecurityFilterChain(HttpSecurity http) throws Exception {


        http
                .securityMatcher("/actuator/**")
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health/**", "/actuator/prometheus").permitAll()
                        .anyRequest().denyAll()
                );


        return http.build();
    }


    /**
     * Cadeia principal da API (@Order(2)).
     */
    @Bean
    @Order(2)


    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {


        var pathMatcher = PathPatternRequestMatcher.withDefaults();


        http
                .csrf(AbstractHttpConfigurer::disable)


                .cors(cors -> cors
                        .configurationSource(corsConfigurationSource())
                )


                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/v1/auth/**",
                                "/error",            // novo
                                "/images/**",
                                "/mcp/**",
                                "/api/files/**",
                                "/oauth2/**",
                                "/login/**",
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()


                        // Importação de usuários por CSV: somente SUPER_ADMIN
                        .requestMatchers(HttpMethod.POST, "/users/csv").hasRole("SUPER_ADMIN")


                        .anyRequest().authenticated()
                )


                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )


                .authenticationProvider(authenticationProvider)


                .addFilterBefore(
                        jwtAuthFilter,
                        UsernamePasswordAuthenticationFilter.class
                )
                .exceptionHandling(exception -> exception
// 1. Retorna 401 para o Android/Mobile e chamadas de API (/api/** ou com header Authorization / Accept: application/json)
                                .defaultAuthenticationEntryPointFor(
                                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                        new OrRequestMatcher(
                                                pathMatcher.matcher("/api/**"),
                                                new RequestHeaderRequestMatcher("Authorization"),
                                                new RequestHeaderRequestMatcher("Accept", "application/json")
                                        )
                                )
// 2. Para acessos comuns pelo navegador (ex: localhost:8080), redireciona direto para o login do Google
                                .defaultAuthenticationEntryPointFor(
                                        new LoginUrlAuthenticationEntryPoint("/oauth2/authorization/google"),
                                        pathMatcher.matcher("/api/**")
                                )
                )
                .oauth2Login(oauth2 -> oauth2
                        .successHandler(oauth2SuccessHandler)
                );


        return http.build();
    }


    @Bean
    public CorsConfigurationSource corsConfigurationSource() {


        CorsConfiguration configuration = new CorsConfiguration();


        configuration.setAllowedOrigins(List.of("*"));
        configuration.setAllowedMethods(List.of("*"));
        configuration.setAllowedHeaders(List.of("*"));


        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();


        source.registerCorsConfiguration("/**", configuration);


        return source;
    }
}