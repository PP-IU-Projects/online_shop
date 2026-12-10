package at.iu.onlineshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import at.iu.onlineshop.entity.Zahlungen;

// Repository für die Tabelle ZAHLUNGEN.
public interface ZahlungenRepository extends JpaRepository<Zahlungen, Long> {
}
