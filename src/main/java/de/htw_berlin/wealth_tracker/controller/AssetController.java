package de.htw_berlin.wealth_tracker.controller;

import de.htw_berlin.wealth_tracker.dto.AssetDTO;
import de.htw_berlin.wealth_tracker.mapper.AssetMapper;
import de.htw_berlin.wealth_tracker.model.Asset;
import de.htw_berlin.wealth_tracker.repository.AssetRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST-Controller für die Verwaltung von Assets.
 * Nutzt AssetDTO für die Kommunikation mit dem Frontend.
 */
@RestController
@RequestMapping("/assets")
public class AssetController {

    private final AssetRepository assetRepository;

    public AssetController(AssetRepository assetRepository) {
        this.assetRepository = assetRepository;
    }

    /** GET /assets – Alle Assets zurückgeben */
    @GetMapping
    public ResponseEntity<List<AssetDTO>> getAssets() {
        List<AssetDTO> dtos = assetRepository.findAll().stream()
                .map(AssetMapper::toDTO)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    /** POST /assets – Neues Asset speichern */
    @PostMapping
    public ResponseEntity<AssetDTO> createAsset(@RequestBody AssetDTO dto) {
        Asset saved = assetRepository.save(AssetMapper.toEntity(dto));
        return ResponseEntity.ok(AssetMapper.toDTO(saved));
    }

    /** PUT /assets/{id} – Asset bearbeiten */
    @PutMapping("/{id}")
    public ResponseEntity<AssetDTO> updateAsset(@PathVariable Long id, @RequestBody AssetDTO dto) {
        dto.setId(id);
        Asset updated = assetRepository.save(AssetMapper.toEntity(dto));
        return ResponseEntity.ok(AssetMapper.toDTO(updated));
    }

    /** DELETE /assets/{id} – Asset löschen */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAsset(@PathVariable Long id) {
        assetRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}