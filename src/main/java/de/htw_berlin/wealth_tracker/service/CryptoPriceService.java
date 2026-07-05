package de.htw_berlin.wealth_tracker.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * Service zum Abrufen aktueller Kryptowährungs-Kurse von der CoinGecko API.
 * Kostenlose öffentliche API, kein API-Key nötig.
 */
@Service
public class CryptoPriceService {

    private final RestClient restClient = RestClient.create();

    // Mapping von Asset-Namen auf CoinGecko-IDs
    private static final Map<String, String> COIN_IDS = Map.of(
            "bitcoin", "bitcoin",
            "ethereum", "ethereum"
    );

    /**
     * Holt den aktuellen Preis einer Kryptowährung in EUR.
     * @param assetName Name des Assets (z.B. "Bitcoin")
     * @return aktueller Preis in EUR, oder null wenn die Währung nicht unterstützt wird
     */
    public Double getCurrentPrice(String assetName) {
        if (assetName == null) return null;

        // Coin-ID aus dem Asset-Namen ermitteln (case-insensitive, erstes passendes Wort)
        String coinId = null;
        String lower = assetName.toLowerCase();
        for (var entry : COIN_IDS.entrySet()) {
            if (lower.contains(entry.getKey())) {
                coinId = entry.getValue();
                break;
            }
        }
        if (coinId == null) return null;

        try {
            // API-Aufruf: https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=eur
            String url = "https://api.coingecko.com/api/v3/simple/price?ids=" + coinId + "&vs_currencies=eur";

            Map<String, Map<String, Double>> response = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(Map.class);

            if (response != null && response.containsKey(coinId)) {
                return response.get(coinId).get("eur");
            }
        } catch (Exception e) {
            // Fehler temporär sichtbar machen für Debugging
            throw new RuntimeException("CoinGecko-Fehler: " + e.getMessage(), e);
        }
        return null;
    }
}