package de.htw_berlin.wealth_tracker;

import de.htw_berlin.wealth_tracker.model.Asset;
import de.htw_berlin.wealth_tracker.repository.AssetRepository;
import de.htw_berlin.wealth_tracker.repository.PricePointRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Setzt beim Start die Datenbank zurück und befüllt sie mit frischen Demo-Assets (2026).
 * ACHTUNG: Löscht alle vorhandenen Daten. Für einmaligen Reset gedacht.
 */
@Component
public class DataLoader {

    private final AssetRepository assetRepository;
    private final PricePointRepository pricePointRepository;

    public DataLoader(AssetRepository assetRepository, PricePointRepository pricePointRepository) {
        this.assetRepository = assetRepository;
        this.pricePointRepository = pricePointRepository;
    }

    @PostConstruct
    @Transactional
    public void loadData() {
        // Alles löschen
        pricePointRepository.deleteAll();
        assetRepository.deleteAll();

        // Frische 2026er Assets
        assetRepository.saveAll(List.of(
                new Asset(null, "MSCI World ETF", "STOCK", 5000.00, 4200.00, 10.5, "EUR", LocalDate.of(2026, 1, 5), "Hauptinvestment"),
                new Asset(null, "Apple Inc.", "STOCK", 2150.00, 1800.00, 12.0, "EUR", LocalDate.of(2026, 1, 5), "Langfristige Position"),
                new Asset(null, "Bitcoin", "CRYPTO", 8200.00, 6500.00, 0.15, "EUR", LocalDate.of(2026, 1, 5), "Spekulativ"),
                new Asset(null, "Ethereum", "CRYPTO", 1900.00, 2400.00, 0.8, "EUR", LocalDate.of(2026, 1, 5), "Aktuell im Minus"),
                new Asset(null, "Tagesgeldkonto", "CASH", 7500.00, 7500.00, 1.0, "EUR", LocalDate.of(2026, 1, 5), "Notgroschen"),
                new Asset(null, "Eigentumswohnung Berlin", "REAL_ESTATE", 285000.00, 240000.00, 1.0, "EUR", LocalDate.of(2026, 1, 5), "Eigennutzung"),
                new Asset(null, "Tesla Inc.", "STOCK", 1240.00, 1500.00, 5.0, "EUR", LocalDate.of(2026, 1, 5), "Volatil")
        ));
    }
}