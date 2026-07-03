package de.htw_berlin.wealth_tracker;

import de.htw_berlin.wealth_tracker.model.Asset;
import de.htw_berlin.wealth_tracker.model.PricePoint;
import de.htw_berlin.wealth_tracker.repository.AssetRepository;
import de.htw_berlin.wealth_tracker.repository.PricePointRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;

/**
 * Erzeugt bei erstem Start Historien-Daten für alle bestehenden Assets.
 * Generiert monatliche Zwischenpunkte zwischen Kaufdatum und heute mit leichter Zufalls-Variation.
 */
@Component
public class HistoryMigrationLoader {

    private final AssetRepository assetRepository;
    private final PricePointRepository pricePointRepository;

    public HistoryMigrationLoader(AssetRepository assetRepository, PricePointRepository pricePointRepository) {
        this.assetRepository = assetRepository;
        this.pricePointRepository = pricePointRepository;
    }

    @PostConstruct
    public void loadHistory() {
        if (pricePointRepository.count() > 0) return;

        List<Asset> assets = assetRepository.findAll();
        Random random = new Random(42); // Fester Seed für reproduzierbare Testdaten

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

            // Ein Punkt pro Woche für flüssigere Kurve
            int weeks = Math.max(2, (int) (totalDays / 7));

            pricePointRepository.save(new PricePoint(null, asset.getId(), start, startValue));

            for (int i = 1; i < weeks; i++) {
                LocalDate date = start.plusDays((totalDays * i) / weeks);
                double linearValue = startValue + (endValue - startValue) * i / (double) weeks;
                // ±4% Variation für realistische Schwankungen
                double variation = 1.0 + (random.nextDouble() - 0.5) * 0.08;
                double value = Math.round(linearValue * variation * 100.0) / 100.0;
                pricePointRepository.save(new PricePoint(null, asset.getId(), date, value));
            }

            pricePointRepository.save(new PricePoint(null, asset.getId(), end, endValue));
        }
    }
}