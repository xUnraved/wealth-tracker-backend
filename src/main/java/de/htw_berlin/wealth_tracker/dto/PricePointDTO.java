package de.htw_berlin.wealth_tracker.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * DTO für einen historischen Wert-Zeitpunkt.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PricePointDTO {
    private Long id;
    private Long assetId;
    private LocalDate date;
    private double value;
}