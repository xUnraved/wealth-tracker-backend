package de.htw_berlin.wealth_tracker;

import de.htw_berlin.wealth_tracker.model.Asset;
import de.htw_berlin.wealth_tracker.model.PricePoint;
import de.htw_berlin.wealth_tracker.repository.AssetRepository;
import de.htw_berlin.wealth_tracker.repository.PricePointRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;

/**
 * Setzt beim Start die Datenbank zurück und befüllt sie mit frischen Demo-Assets (2026)
 * inklusive monatlicher Historien-Punkte. Läuft nach vollem Applikationsstart.
 * ACHTUNG: Löscht alle vorhandenen Daten.
 */
@Component
public class DataLoader {

    private final AssetRepository assetRepository;
    private final PricePointRepository pricePointRepository;

    public DataLoader(AssetRepository assetRepository, PricePointRepository pricePointRepository) {
        this.assetRepository = assetRepository;
        this.pricePointRepository = pricePointRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void loadData() {
        // Alles löschen
        pricePointRepository.deleteAll();
        assetRepository.deleteAll();

        // Frische 2026er Assets
        List<Asset> assets = assetRepository.saveAll(List.of(
                new Asset(null, "MSCI World ETF", "STOCK", 5000.00, 4200.00, 10.5, "EUR", LocalDate.of(2026, 1, 5), "Hauptinvestment"),
                new Asset(null, "Apple Inc.", "STOCK", 2150.00, 1800.00, 12.0, "EUR", LocalDate.of(2026, 1, 5), "Langfristige Position"),
                new Asset(null, "Bitcoin", "CRYPTO", 8200.00, 6500.00, 0.15, "EUR", LocalDate.of(2026, 1, 5), "Spekulativ"),
                new Asset(null, "Ethereum", "CRYPTO", 1900.00, 2400.00, 0.8, "EUR", LocalDate.of(2026, 1, 5), "Aktuell im Minus"),
                new Asset(null, "Tagesgeldkonto", "CASH", 7500.00, 7500.00, 1.0, "EUR", LocalDate.of(2026, 1, 5), "Notgroschen"),
                new Asset(null, "Eigentumswohnung Berlin", "REAL_ESTATE", 285000.00, 240000.00, 1.0, "EUR", LocalDate.of(2026, 1, 5), "Eigennutzung"),
                new Asset(null, "Tesla Inc.", "STOCK", 1240.00, 1500.00, 5.0, "EUR", LocalDate.of(2026, 1, 5), "Volatil")
        ));

        // Historie für jedes Asset erzeugen
        Random random = new Random(42);

        for (Asset asset : assets) {
            LocalDate start = asset.getPurchaseDate();
            LocalDate end = LocalDate.now();
            double startValue = asset.getPurchasePrice();
            double endValue = asset.getCurrentValue();

            long totalDays = start.until(end).getDays();
            if (totalDays <= 0) {
                pricePointRepository.save(new PricePoint(null, asset.getId(), start, startValue));
                continue;
            }

            int months = Math.max(2, (int) (totalDays / 30));

            pricePointRepository.save(new PricePoint(null, asset.getId(), start, startValue));

            for (int i = 1; i < months; i++) {
                LocalDate date = start.plusDays((totalDays * i) / months);
                double linearValue = startValue + (endValue - startValue) * i / (double) months;
                double variation = 1.0 + (random.nextDouble() - 0.5) * 0.08;
                double value = Math.round(linearValue * variation * 100.0) / 100.0;
                pricePointRepository.save(new PricePoint(null, asset.getId(), date, value));
            }

            pricePointRepository.save(new PricePoint(null, asset.getId(), end, endValue));
        }
    }
}