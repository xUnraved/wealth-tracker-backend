package de.htw_berlin.wealth_tracker.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.htw_berlin.wealth_tracker.dto.AssetDTO;
import de.htw_berlin.wealth_tracker.repository.AssetRepository;
import de.htw_berlin.wealth_tracker.repository.PricePointRepository;
import de.htw_berlin.wealth_tracker.service.CryptoPriceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testet die Eingabe-Validierung des AssetControllers.
 * Nutzt @WebMvcTest, damit die Validierung im HTTP-Layer greift.
 */
@WebMvcTest(AssetController.class)
class AssetValidationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    // Abhängigkeiten des Controllers werden gemockt
    @MockBean private AssetRepository assetRepository;
    @MockBean private PricePointRepository pricePointRepository;
    @MockBean private CryptoPriceService cryptoPriceService;

    /** Test: Ein Asset mit leerem Namen wird mit 400 Bad Request abgelehnt */
    @Test
    void createAsset_withBlankName_returnsBadRequest() throws Exception {
        AssetDTO invalid = new AssetDTO(null, "", "STOCK", 100, 90, 1, "EUR", LocalDate.of(2024, 1, 1), "");

        mockMvc.perform(post("/assets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    /** Test: Ein Asset mit negativem Wert wird mit 400 Bad Request abgelehnt */
    @Test
    void createAsset_withNegativeValue_returnsBadRequest() throws Exception {
        AssetDTO invalid = new AssetDTO(null, "Bitcoin", "CRYPTO", -100, 90, 1, "EUR", LocalDate.of(2024, 1, 1), "");

        mockMvc.perform(post("/assets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }
}