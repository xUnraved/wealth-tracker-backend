package de.htw_berlin.wealth_tracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Data Transfer Object für Assets mit Eingabe-Validierung.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AssetDTO {
    private Long id;

    @NotBlank(message = "Name darf nicht leer sein")
    private String name;

    @NotBlank(message = "Kategorie darf nicht leer sein")
    private String category;

    @PositiveOrZero(message = "Aktueller Wert darf nicht negativ sein")
    private double currentValue;

    @PositiveOrZero(message = "Kaufpreis darf nicht negativ sein")
    private double purchasePrice;

    @PositiveOrZero(message = "Menge darf nicht negativ sein")
    private double quantity;

    @NotBlank(message = "Währung darf nicht leer sein")
    private String currency;

    private LocalDate purchaseDate;
    private String notes;
}