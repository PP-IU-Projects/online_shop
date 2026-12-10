package at.iu.onlineshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import at.iu.onlineshop.entity.Benutzer;

import java.util.List;
import java.util.Optional;

// Repository für die Datenbanktabelle BENUTZER.
//
// JpaRepository stellt fertige Datenbankoperationen bereit.
// Benutzer ist die zugehörige Entity.
// Long ist der Datentyp des Primärschlüssels.
public interface BenutzerRepository extends JpaRepository<Benutzer, Long> {
	boolean existsByEmail(String email);
	
	// Benutzer anhand der E-Mail-Adresse suchen
	Optional<Benutzer> findByEmail(String email);
	List<Benutzer> findByRolle(String rolle);
}
