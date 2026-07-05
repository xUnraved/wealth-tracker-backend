package de.htw_berlin.wealth_tracker.mapper;

import de.htw_berlin.wealth_tracker.dto.AssetDTO;
import de.htw_berlin.wealth_tracker.model.Asset;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit-Tests für den AssetMapper.
 * Prüft die Konvertierung zwischen Asset-Entity und AssetDTO in beide Richtungen.
 */
class AssetMapperTest {

    /** Test für toDTO() – wandelt eine Asset-Entity in ein DTO um */
    @Test
    void toDTO_convertsEntityToDto() {
        Asset asset = new Asset(1L, "Bitcoin", "CRYPTO", 8000, 6000, 0.1, "EUR", LocalDate.of(2024, 1, 1), "Test-Notiz");

        AssetDTO dto = AssetMapper.toDTO(asset);

        // Alle Felder müssen korrekt übertragen sein
        assertEquals(1L, dto.getId());
        assertEquals("Bitcoin", dto.getName());
        assertEquals("CRYPTO", dto.getCategory());
        assertEquals(8000, dto.getCurrentValue());
        assertEquals(6000, dto.getPurchasePrice());
        assertEquals(0.1, dto.getQuantity());
        assertEquals("EUR", dto.getCurrency());
        assertEquals(LocalDate.of(2024, 1, 1), dto.getPurchaseDate());
        assertEquals("Test-Notiz", dto.getNotes());
    }

    /** Test für toEntity() – wandelt ein DTO in eine Asset-Entity um */
    @Test
    void toEntity_convertsDtoToEntity() {
        AssetDTO dto = new AssetDTO(2L, "Apple", "STOCK", 3100, 1800, 18, "EUR", LocalDate.of(2020, 3, 20), "Aktie");

        Asset asset = AssetMapper.toEntity(dto);

        // Alle Felder müssen korrekt übertragen sein
        assertEquals(2L, asset.getId());
        assertEquals("Apple", asset.getName());
        assertEquals("STOCK", asset.getCategory());
        assertEquals(3100, asset.getCurrentValue());
        assertEquals(1800, asset.getPurchasePrice());
        assertEquals(18, asset.getQuantity());
        assertEquals("EUR", asset.getCurrency());
        assertEquals(LocalDate.of(2020, 3, 20), asset.getPurchaseDate());
        assertEquals("Aktie", asset.getNotes());
    }
}