package at.iu.onlineshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import at.iu.onlineshop.entity.Bestellung;
import java.util.List;

// Repository für die Tabelle BESTELLUNG.
public interface BestellungRepository extends JpaRepository<Bestellung, Long> {
	// Alle Bestellungen eines bestimmten Benutzers finden
	List<Bestellung> findByBenutzer_BenutzerId(Long benutzerId);
	
}
