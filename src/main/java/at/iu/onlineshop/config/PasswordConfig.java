package at.iu.onlineshop.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

//Kennzeichnet diese Klasse als Konfigurationsklasse für Spring Boot
@Configuration
public class PasswordConfig {

 // Stellt einen PasswordEncoder als Spring-Bean bereit
 // Dadurch kann der Encoder automatisch in anderen Klassen verwendet werden
 @Bean
 public PasswordEncoder passwordEncoder() {

     // Erstellt einen BCryptPasswordEncoder zum sicheren Hashen von Passwörtern
     return new BCryptPasswordEncoder();
    }
}
