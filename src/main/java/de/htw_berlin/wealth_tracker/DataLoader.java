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
 * Setzt beim Start die Datenbank zurück und befüllt sie mit realistischen Demo-Assets
 * inklusive monatlicher Historien-Punkte mit kategorie-spezifischer Volatilität.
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
        // TEMPORÄR: Nur löschen, nichts laden
        pricePointRepository.deleteAll();
        assetRepository.deleteAll();
    }

    /**
     * Erzeugt monatliche Historien-Punkte vom Kaufdatum bis heute.
     * Nutzt einen "Random-Walk" um den linearen Trend für realistische Kurven.
     */
    private void generateHistory(Asset asset, double volatility, Random random) {
        LocalDate start = asset.getPurchaseDate();
        LocalDate end = LocalDate.now();
        double startValue = asset.getPurchasePrice();
        double endValue = asset.getCurrentValue();

        long totalDays = start.until(end).getDays();
        if (totalDays <= 0) {
            pricePointRepository.save(new PricePoint(null, asset.getId(), start, startValue));
            return;
        }

        int months = Math.max(2, (int) (totalDays / 30));

        pricePointRepository.save(new PricePoint(null, asset.getId(), start, Math.round(startValue)));

        for (int i = 1; i < months; i++) {
            LocalDate date = start.plusDays((totalDays * i) / months);
            double progress = i / (double) months;
            // Linearer Trend von Kauf- zu aktuellem Wert
            double trend = startValue + (endValue - startValue) * progress;
            // Zufalls-Schwankung um den Trend (nimmt zum Ende hin ab damit Endwert stimmt)
            double swing = (random.nextDouble() - 0.5) * 2 * volatility * (1 - progress * 0.5);
            double value = trend * (1 + swing);
            pricePointRepository.save(new PricePoint(null, asset.getId(), date, Math.round(value)));
        }

        pricePointRepository.save(new PricePoint(null, asset.getId(), end, Math.round(endValue)));
    }
}