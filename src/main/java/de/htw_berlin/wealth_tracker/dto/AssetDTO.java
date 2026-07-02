package de.htw_berlin.wealth_tracker.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Data Transfer Object für Assets.
 * Wird zwischen Frontend und Backend übertragen – trennt die API-Ebene
 * von der Datenbank-Entity.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AssetDTO {
    private Long id;
    private String name;
    private String category;
    private double currentValue;
    private double purchasePrice;
    private double quantity;
    private String currency;
    private LocalDate purchaseDate;
    private String notes;
}