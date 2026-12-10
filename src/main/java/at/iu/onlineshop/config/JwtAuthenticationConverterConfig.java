package at.iu.onlineshop.config;

import java.util.Collection;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

@Configuration
public class JwtAuthenticationConverterConfig {

    // Benutzerrolle aus dem JWT auslesen und in eine Berechtigung umwandeln
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();

        // Eigenen Converter fuer den Claim "role" festlegen
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {

            String rolle = jwt.getClaimAsString("role");

            // Rollen in Spring-Security-Berechtigungen umwandeln
            return List.of(
                    new SimpleGrantedAuthority("ROLE_" + rolle)
            );
        });

        return converter;
    }
}