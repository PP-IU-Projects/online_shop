package at.iu.onlineshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import at.iu.onlineshop.entity.Kategorie;

// Repository für die Tabelle KATEGORIE.
public interface KategorieRepository extends JpaRepository<Kategorie, Long> {
}
