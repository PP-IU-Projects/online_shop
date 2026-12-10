package at.iu.onlineshop.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;

@Configuration
public class SecurityConfig {
	
	private final JwtAuthenticationConverter jwtAuthenticationConverter;
	
	@Bean
	public CorsConfigurationSource corsConfigurationSource() {

	    CorsConfiguration configuration = new CorsConfiguration();

	    configuration.setAllowedOrigins(
	        List.of("http://localhost:5173", "http://localhost:4173")
	    );configuration.setAllowedOrigins(
    List.of(
        "http://localhost:5173",
        "http://localhost:4173",
        "https://localhost:8443"
    )
);

	 // Erlaubte HTTP-Methoden für das React-Frontend.
	    configuration.setAllowedMethods(
	        List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
	    );

	    configuration.setAllowedHeaders(
	        List.of("Authorization", "Content-Type")
	    );

	    configuration.setAllowCredentials(false);

	    UrlBasedCorsConfigurationSource source =
	        new UrlBasedCorsConfigurationSource();

	    source.registerCorsConfiguration("/**", configuration);

	    return source;
	}
	
	public SecurityConfig(
	        JwtAuthenticationConverter jwtAuthenticationConverter) {
	    this.jwtAuthenticationConverter = jwtAuthenticationConverter;
	}
	
    // Definiert die Sicherheitsregeln für HTTP-Anfragen
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            // CSRF-Schutz fuer die zustandslose REST-API deaktivieren
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        	.csrf(csrf -> csrf.disable())

            // Keine serverseitigen HTTP-Sitzungen verwenden
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // JWT-Verarbeitung und Rollen-Converter konfigurieren
            .oauth2ResourceServer(oauth2 -> oauth2
            	    .jwt(jwt -> jwt
            	        .jwtAuthenticationConverter(jwtAuthenticationConverter)
            	    )
            	)

            // Zugriffsrechte fuer die Endpunkte festlegen
            .authorizeHttpRequests(auth -> auth

                // Registrierung ohne Anmeldung erlauben
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/benutzer/registrieren"
                ).permitAll()

                // Login ohne Anmeldung erlauben
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/benutzer/login"
                ).permitAll()

             // Produktübersicht ohne Anmeldung erlauben
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/produkte"
                ).permitAll()
                
             // Kategorieübersicht ohne Anmeldung erlauben
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/kategorien"
                ).permitAll()
                
                // Fehlerbehandlung erlauben
                .requestMatchers("/error").permitAll()
               
                // Alle Admin-Endpunkte nur für Administratoren freigeben
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                
             // Kategorien erstellen, bearbeiten und löschen nur für Admins
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/kategorien"
                ).hasRole("ADMIN")
                
             // Kategorien bearbeiten nur für Administratoren
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/kategorien/**"
                ).hasRole("ADMIN")
                
             // Kategorien löschen nur für Administratoren
                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/kategorien/**"
                ).hasRole("ADMIN")   
                
             // Produkte erstellen nur für Administratoren
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/produkte"
                ).hasRole("ADMIN")
                
             // Produkte bearbeiten nur für Administratoren
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/produkte/**"
                ).hasRole("ADMIN")
                
             // Produkte loeschen nur fuer Administratoren
                .requestMatchers(
                		HttpMethod.DELETE,
                		"/api/produkte/**"
                		).hasRole("ADMIN")
              
             // Produktbilder hochladen nur für Administratoren
                .requestMatchers(
                        HttpMethod.POST,
                        "/api/produkte/*/bild"
                ).hasRole("ADMIN")   
                
                .requestMatchers(
                        HttpMethod.GET,
                        "/uploads/produkte/**"
                ).permitAll()   
                
             // Kategorien für alle Besucher freigeben
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/kategorien"
                ).permitAll()

             // Kundenkonten anonymisieren nur für Administratoren
                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/benutzer/admin/kunden/**"
                ).hasRole("ADMIN")
                
                // Alle übrigen Endpunkte benötigen eine Anmeldung
                .anyRequest().authenticated()
                );
        

        return http.build();
    }
}
