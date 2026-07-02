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
 * Generiert 6 Zwischenpunkte zwischen Kaufdatum und heute mit leichter Zufalls-Variation.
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
        if (pricePointRepository.count() > 0) return; // Nur laden wenn noch keine Historie existiert

        List<Asset> assets = assetRepository.findAll();
        Random random = new Random();

        for (Asset asset : assets) {
            LocalDate start = asset.getPurchaseDate();
            LocalDate end = LocalDate.now();
            double startValue = asset.getPurchasePrice();
            double endValue = asset.getCurrentValue();

            // Kaufpreis als ersten Punkt
            pricePointRepository.save(new PricePoint(null, asset.getId(), start, startValue));

            // 6 Zwischenpunkte interpolieren mit leichter Variation
            long totalDays = start.until(end).getDays();
            if (totalDays > 0) {
                for (int i = 1; i <= 6; i++) {
                    LocalDate date = start.plusDays((totalDays * i) / 7);
                    double linearValue = startValue + (endValue - startValue) * i / 7.0;
                    // ±5% Variation für realistische Schwankungen
                    double variation = 1.0 + (random.nextDouble() - 0.5) * 0.1;
                    double value = Math.round(linearValue * variation * 100.0) / 100.0;
                    pricePointRepository.save(new PricePoint(null, asset.getId(), date, value));
                }
            }

            // Aktuellen Wert als letzten Punkt
            pricePointRepository.save(new PricePoint(null, asset.getId(), end, endValue));
        }
    }
}