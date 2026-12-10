package at.iu.onlineshop.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;

@Service
public class JwtService {

    // Geheimer Schluessel aus der application.properties
    @Value("${jwt.secret}")
    private String secret;

    // Gueltigkeitsdauer des Tokens in Millisekunden
    @Value("${jwt.expiration}")
    private long expiration;
    
    private final JwtEncoder jwtEncoder;

 // JWT-Encoder über den Konstruktor einbinden
 public JwtService(JwtEncoder jwtEncoder) {
     this.jwtEncoder = jwtEncoder;
 }

 // JWT für einen angemeldeten Benutzer erstellen
 public String generateToken(String email, String rolle) {

     // Aktuelle Zeit ermitteln
     Instant jetzt = Instant.now();

     // Informationen für das JWT festlegen
     JwtClaimsSet claims = JwtClaimsSet.builder()
             .issuer("online-shop")
             .issuedAt(jetzt)
             .expiresAt(jetzt.plus(expiration, ChronoUnit.MILLIS))
             .subject(email)
             .claim("role", rolle)
             .build();

  // Signaturalgorithmus HS256 festlegen
     JwsHeader header = JwsHeader
             .with(MacAlgorithm.HS256)
             .build();

     // JWT mit dem festgelegten Algorithmus signieren
     return jwtEncoder.encode(
             JwtEncoderParameters.from(header, claims)
     ).getTokenValue();
 }
}