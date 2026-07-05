package de.htw_berlin.wealth_tracker.controller;

import de.htw_berlin.wealth_tracker.dto.AssetDTO;
import de.htw_berlin.wealth_tracker.model.Asset;
import de.htw_berlin.wealth_tracker.model.PricePoint;
import de.htw_berlin.wealth_tracker.repository.AssetRepository;
import de.htw_berlin.wealth_tracker.repository.PricePointRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit-Tests für den AssetController.
 * Nutzt gemockte Repositories – keine echte Datenbank nötig.
 * Jede Controller-Methode wird mit Testdaten geprüft.
 */
class AssetControllerTest {

    // Gemockte Repositories
    private final AssetRepository assetRepository = mock(AssetRepository.class);
    private final PricePointRepository pricePointRepository = mock(PricePointRepository.class);

    // Controller mit den Mocks
    private final AssetController controller = new AssetController(assetRepository, pricePointRepository);

    /** Test für getAssets() – gibt alle Assets als DTOs zurück */
    @Test
    void getAssets_returnsAllAssets() {
        // Testdaten vorbereiten
        Asset asset = new Asset(1L, "Bitcoin", "CRYPTO", 8000, 6000, 0.1, "EUR", LocalDate.of(2024, 1, 1), "Test");
        when(assetRepository.findAll()).thenReturn(List.of(asset));

        // Methode aufrufen
        ResponseEntity<List<AssetDTO>> response = controller.getAssets();

        // Prüfen
        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().size());
        assertEquals("Bitcoin", response.getBody().get(0).getName());
    }

    /** Test für createAsset() – speichert ein neues Asset */
    @Test
    void createAsset_savesAsset() {
        AssetDTO dto = new AssetDTO(null, "Ethereum", "CRYPTO", 1900, 2400, 0.8, "EUR", LocalDate.of(2024, 3, 10), "Test");
        Asset saved = new Asset(5L, "Ethereum", "CRYPTO", 1900, 2400, 0.8, "EUR", LocalDate.of(2024, 3, 10), "Test");
        when(assetRepository.save(any(Asset.class))).thenReturn(saved);

        ResponseEntity<AssetDTO> response = controller.createAsset(dto);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Ethereum", response.getBody().getName());
        assertEquals(5L, response.getBody().getId());
        // Repository muss aufgerufen worden sein
        verify(assetRepository, atLeastOnce()).save(any(Asset.class));
    }

    /** Test für updateAsset() – aktualisiert ein bestehendes Asset */
    @Test
    void updateAsset_updatesAsset() {
        Asset existing = new Asset(3L, "Alt", "STOCK", 100, 90, 1, "EUR", LocalDate.of(2024, 1, 1), "");
        Asset updated = new Asset(3L, "Neu", "STOCK", 200, 90, 1, "EUR", LocalDate.of(2024, 1, 1), "");
        when(assetRepository.findById(3L)).thenReturn(Optional.of(existing));
        when(assetRepository.save(any(Asset.class))).thenReturn(updated);

        AssetDTO dto = new AssetDTO(3L, "Neu", "STOCK", 200, 90, 1, "EUR", LocalDate.of(2024, 1, 1), "");
        ResponseEntity<AssetDTO> response = controller.updateAsset(3L, dto);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Neu", response.getBody().getName());
        assertEquals(200, response.getBody().getCurrentValue());
    }

    /** Test für deleteAsset() – löscht ein Asset und seine Historie */
    @Test
    void deleteAsset_deletesAsset() {
        ResponseEntity<Void> response = controller.deleteAsset(7L);

        assertEquals(204, response.getStatusCode().value());
        // Beide Lösch-Methoden müssen aufgerufen worden sein
        verify(pricePointRepository).deleteByAssetId(7L);
        verify(assetRepository).deleteById(7L);
    }

    /** Test für getHistory() – gibt die Wert-Historie eines Assets zurück */
    @Test
    void getHistory_returnsHistory() {
        List<PricePoint> points = List.of(
                new PricePoint(1L, 2L, LocalDate.of(2024, 1, 1), 4200),
                new PricePoint(2L, 2L, LocalDate.of(2024, 6, 1), 5000)
        );
        when(pricePointRepository.findByAssetIdOrderByDateAsc(2L)).thenReturn(points);

        var response = controller.getHistory(2L);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(2, response.getBody().size());
        assertEquals(4200, response.getBody().get(0).getValue());
    }
}