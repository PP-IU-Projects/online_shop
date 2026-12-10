package at.iu.onlineshop.config;

import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nimbusds.jose.proc.SecurityContext;

import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

@Configuration
public class JwtConfig {

    // Geheimer Schluessel aus der application.properties
    @Value("${jwt.secret}")
    private String secret;

    // JWT-Encoder als Spring-Bean bereitstellen
    @Bean
    public JwtEncoder jwtEncoder() {

        // Base64-Schluessel in Bytes umwandeln
        byte[] keyBytes = Base64.getDecoder().decode(secret);

        // HMAC-SHA256-Schluessel erstellen
        SecretKey secretKey = new SecretKeySpec(
                keyBytes,
                "HmacSHA256"
        );

        // JWT-Encoder mit dem geheimen Schluessel erstellen
        return new NimbusJwtEncoder(
                new ImmutableSecret<SecurityContext>(secretKey)
        );
    }
    
 // JWT-Decoder als Spring-Bean bereitstellen
    @Bean
    public JwtDecoder jwtDecoder() {

        // Base64-Schluessel in Bytes umwandeln
        byte[] keyBytes = Base64.getDecoder().decode(secret);

        // HMAC-SHA256-Schluessel erstellen
        SecretKey secretKey = new SecretKeySpec(
                keyBytes,
                "HmacSHA256"
        );

        // JWT-Decoder mit dem geheimen Schluessel erstellen
        return NimbusJwtDecoder
                .withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }
}