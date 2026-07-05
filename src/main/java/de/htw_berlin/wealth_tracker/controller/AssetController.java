package de.htw_berlin.wealth_tracker.controller;

import de.htw_berlin.wealth_tracker.dto.AssetDTO;
import de.htw_berlin.wealth_tracker.dto.PricePointDTO;
import de.htw_berlin.wealth_tracker.mapper.AssetMapper;
import de.htw_berlin.wealth_tracker.model.Asset;
import de.htw_berlin.wealth_tracker.model.PricePoint;
import de.htw_berlin.wealth_tracker.repository.AssetRepository;
import de.htw_berlin.wealth_tracker.repository.PricePointRepository;
import de.htw_berlin.wealth_tracker.service.CryptoPriceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST-Controller für die Verwaltung von Assets und deren Wert-Historie.
 */
@RestController
@RequestMapping("/assets")
public class AssetController {

    private final AssetRepository assetRepository;
    private final PricePointRepository pricePointRepository;
    private final CryptoPriceService cryptoPriceService;

    public AssetController(AssetRepository assetRepository,
                           PricePointRepository pricePointRepository,
                           CryptoPriceService cryptoPriceService) {
        this.assetRepository = assetRepository;
        this.pricePointRepository = pricePointRepository;
        this.cryptoPriceService = cryptoPriceService;
    }

    /** GET /assets – Alle Assets zurückgeben */
    @GetMapping
    public ResponseEntity<List<AssetDTO>> getAssets() {
        List<AssetDTO> dtos = assetRepository.findAll().stream()
                .map(AssetMapper::toDTO)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    /** POST /assets – Neues Asset speichern und ersten Historien-Punkt anlegen */
    @PostMapping
    public ResponseEntity<AssetDTO> createAsset(@Valid @RequestBody AssetDTO dto) {
        Asset saved = assetRepository.save(AssetMapper.toEntity(dto));
        pricePointRepository.save(new PricePoint(null, saved.getId(), saved.getPurchaseDate(), saved.getPurchasePrice()));
        if (saved.getCurrentValue() != saved.getPurchasePrice()) {
            pricePointRepository.save(new PricePoint(null, saved.getId(), LocalDate.now(), saved.getCurrentValue()));
        }
        return ResponseEntity.ok(AssetMapper.toDTO(saved));
    }

    /** PUT /assets/{id} – Asset bearbeiten und Historien-Punkt anlegen wenn sich currentValue ändert */
    @PutMapping("/{id}")
    public ResponseEntity<AssetDTO> updateAsset(@PathVariable Long id, @Valid @RequestBody AssetDTO dto) {
        Asset existing = assetRepository.findById(id).orElseThrow();
        double oldValue = existing.getCurrentValue();

        dto.setId(id);
        Asset updated = assetRepository.save(AssetMapper.toEntity(dto));

        if (updated.getCurrentValue() != oldValue) {
            pricePointRepository.save(new PricePoint(null, id, LocalDate.now(), updated.getCurrentValue()));
        }

        return ResponseEntity.ok(AssetMapper.toDTO(updated));
    }

    /** DELETE /assets/{id} – Asset und seine Historie löschen */
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deleteAsset(@PathVariable Long id) {
        pricePointRepository.deleteByAssetId(id);
        assetRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /** GET /assets/{id}/history – Wert-Historie eines Assets */
    @GetMapping("/{id}/history")
    public ResponseEntity<List<PricePointDTO>> getHistory(@PathVariable Long id) {
        List<PricePointDTO> history = pricePointRepository.findByAssetIdOrderByDateAsc(id).stream()
                .map(p -> new PricePointDTO(p.getId(), p.getAssetId(), p.getDate(), p.getValue()))
                .toList();
        return ResponseEntity.ok(history);
    }

    /** GET /assets/{id}/live-price – Aktuellen Krypto-Kurs von CoinGecko holen */
    @GetMapping("/{id}/live-price")
    public ResponseEntity<Double> getLivePrice(@PathVariable Long id) {
        Asset asset = assetRepository.findById(id).orElseThrow();
        Double price = cryptoPriceService.getCurrentPrice(asset.getName());
        if (price == null) {
            // 404 wenn keine Krypto oder API nicht erreichbar
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(price);
    }
}