package at.iu.onlineshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import at.iu.onlineshop.entity.Warenkorb;
import java.util.Optional;

// Repository für die Tabelle WARENKORB.
public interface WarenkorbRepository extends JpaRepository<Warenkorb, Long> {
	
	Optional<Warenkorb> findByBenutzer_BenutzerId(Long benutzerId);
}
