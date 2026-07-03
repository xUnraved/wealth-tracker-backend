package de.htw_berlin.wealth_tracker;

import de.htw_berlin.wealth_tracker.model.Asset;
import de.htw_berlin.wealth_tracker.model.PricePoint;
import de.htw_berlin.wealth_tracker.repository.AssetRepository;
import de.htw_berlin.wealth_tracker.repository.PricePointRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;

/**
 * Erzeugt nach dem Start monatliche Historien-Punkte für alle Assets
 * von Anfang 2026 bis heute, mit realistischer Zufalls-Variation.
 * Läuft nach DataLoader (ApplicationReadyEvent).
 */
@Component
public class HistoryMigrationLoader {

    private final AssetRepository assetRepository;
    private final PricePointRepository pricePointRepository;

    public HistoryMigrationLoader(AssetRepository assetRepository, PricePointRepository pricePointRepository) {
        this.assetRepository = assetRepository;
        this.pricePointRepository = pricePointRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void loadHistory() {
        if (pricePointRepository.count() > 0) return;

        List<Asset> assets = assetRepository.findAll();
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

            // Monatliche Punkte für flüssige Kurve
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