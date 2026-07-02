package de.htw_berlin.wealth_tracker.mapper;

import de.htw_berlin.wealth_tracker.dto.AssetDTO;
import de.htw_berlin.wealth_tracker.model.Asset;

/**
 * Mapper zwischen Asset-Entity und AssetDTO.
 * Konvertiert in beide Richtungen.
 */
public class AssetMapper {

    public static AssetDTO toDTO(Asset asset) {
        return new AssetDTO(
                asset.getId(),
                asset.getName(),
                asset.getCategory(),
                asset.getCurrentValue(),
                asset.getPurchasePrice(),
                asset.getQuantity(),
                asset.getCurrency(),
                asset.getPurchaseDate(),
                asset.getNotes()
        );
    }

    public static Asset toEntity(AssetDTO dto) {
        return new Asset(
                dto.getId(),
                dto.getName(),
                dto.getCategory(),
                dto.getCurrentValue(),
                dto.getPurchasePrice(),
                dto.getQuantity(),
                dto.getCurrency(),
                dto.getPurchaseDate(),
                dto.getNotes()
        );
    }
}