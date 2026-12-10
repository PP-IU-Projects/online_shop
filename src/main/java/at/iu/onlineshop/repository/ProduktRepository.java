package at.iu.onlineshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import at.iu.onlineshop.entity.Produkt;

public interface ProduktRepository extends JpaRepository<Produkt, Long> {

    // Lagerbestand nur reduzieren, wenn genügend Produkte verfügbar sind
    // und das Produkt weiterhin aktiv ist.
    @Modifying
    @Query("""
        UPDATE Produkt p
        SET p.lagerbestand = p.lagerbestand - :menge
        WHERE p.produktId = :produktId
        AND p.lagerbestand >= :menge
        AND p.aktiv = true
        """)
    int lagerbestandReduzierenWennVerfuegbar(
            @Param("produktId") Long produktId,
            @Param("menge") int menge
    );
}