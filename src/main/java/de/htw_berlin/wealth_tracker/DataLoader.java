package de.htw_berlin.wealth_tracker;

import de.htw_berlin.wealth_tracker.model.Asset;
import de.htw_berlin.wealth_tracker.model.PricePoint;
import de.htw_berlin.wealth_tracker.repository.AssetRepository;
import de.htw_berlin.wealth_tracker.repository.PricePointRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;

/**
 * Befüllt die Datenbank einmalig mit realistischen Demo-Assets inklusive
 * monatlicher Historien-Punkte mit kategorie-spezifischer Volatilität.
 * Lädt nur wenn die Datenbank leer ist. Läuft nicht im Test-Profil.
 */
@Component
@Profile("!test")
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
        // Nur laden wenn die Datenbank leer ist (verhindert Duplikate bei jedem Neustart)
        if (assetRepository.count() > 0) return;

        List<Asset> assets = assetRepository.saveAll(List.of(
                // name, kategorie, aktuellerWert, kaufpreis, menge, währung, kaufdatum, notiz
                new Asset(null, "Tagesgeldkonto", "CASH", 12000, 12000, 1, "EUR", LocalDate.of(2020, 1, 1), "Notgroschen & Puffer"),
                new Asset(null, "Eigentumswohnung Berlin", "REAL_ESTATE", 340000, 240000, 1, "EUR", LocalDate.of(2020, 2, 1), "Vermietet, Wertsteigerung"),
                new Asset(null, "MSCI World ETF", "STOCK", 8400, 4200, 42, "EUR", LocalDate.of(2020, 3, 15), "Sparplan seit Corona"),
                new Asset(null, "Apple Inc.", "STOCK", 3100, 1800, 18, "EUR", LocalDate.of(2020, 5, 20), "Corona-Dip gekauft"),
                new Asset(null, "Gold ETC", "OTHER", 3400, 3000, 5, "EUR", LocalDate.of(2020, 8, 15), "Krisenabsicherung"),
                new Asset(null, "Bitcoin", "CRYPTO", 12500, 6500, 0.22, "EUR", LocalDate.of(2020, 11, 10), "HODL"),
                new Asset(null, "Ethereum", "CRYPTO", 4800, 2400, 2.1, "EUR", LocalDate.of(2021, 2, 18), "Zweite Krypto-Position"),
                new Asset(null, "SpaceX (Pre-IPO)", "OTHER", 15000, 8000, 1, "EUR", LocalDate.of(2021, 7, 1), "Private Beteiligung über Fonds"),
                new Asset(null, "Tesla Inc.", "STOCK", 2200, 3500, 8, "EUR", LocalDate.of(2021, 11, 5), "Zu teuer eingestiegen"),
                new Asset(null, "NVIDIA Corp.", "STOCK", 6800, 1200, 15, "EUR", LocalDate.of(2022, 8, 12), "KI-Boom mitgenommen")
        ));

        Random random = new Random(42);

        for (Asset asset : assets) {
            double volatility = switch (asset.getCategory()) {
                case "CRYPTO" -> 0.18;
                case "STOCK"  -> 0.09;
                case "OTHER"  -> 0.12;
                case "REAL_ESTATE" -> 0.02;
                case "CASH"   -> 0.001;
                default -> 0.08;
            };
            generateHistory(asset, volatility, random);
        }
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
            double trend = startValue + (endValue - startValue) * progress;
            double swing = (random.nextDouble() - 0.5) * 2 * volatility * (1 - progress * 0.5);
            double value = trend * (1 + swing);
            pricePointRepository.save(new PricePoint(null, asset.getId(), date, Math.round(value)));
        }

        pricePointRepository.save(new PricePoint(null, asset.getId(), end, Math.round(endValue)));
    }
}