package at.iu.onlineshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import at.iu.onlineshop.entity.Bestellposition;
import java.util.List;

// Repository für die Tabelle BESTELLPOSITION.
public interface BestellpositionRepository
        extends JpaRepository<Bestellposition, Long> {
	
	// Alle Positionen einer bestimmten Bestellung finden
	List<Bestellposition> findByBestellung_BestellungId(Long bestellungId);
	
}
