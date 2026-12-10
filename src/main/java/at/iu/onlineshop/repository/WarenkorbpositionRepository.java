package at.iu.onlineshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import at.iu.onlineshop.entity.Warenkorbposition;

import java.util.List;
import java.util.Optional;

// Repository für die Tabelle WARENKORBPOSITIONEN.
public interface WarenkorbpositionRepository
        extends JpaRepository<Warenkorbposition, Long> {
	
	Optional<Warenkorbposition> findByWarenkorb_WarenkorbIdAndProdukt_ProduktId(
	        Long warenkorbId, Long produktId);
	// Alle Positionen eines bestimmten Warenkorbs abrufen.
	List<Warenkorbposition> findByWarenkorb_WarenkorbId(Long warenkorbId);
}
