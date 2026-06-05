package com.dealership.inventory;

import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dealership.TestcontainersConfiguration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@org.springframework.security.test.context.support.WithMockUser(roles = "ADMIN")
class VehicleTypeRegistryIntegrationTests {

    private static final Pattern ID_PATTERN = Pattern.compile("\"id\":(\\d+)");

    @Autowired
    private MockMvc mockMvc;

    @Test
    void exposesSeededVehicleTypes() throws Exception {
        mockMvc.perform(get("/api/v1/vehicle-types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].typeKey", hasItems("electric-car", "cargo-bike")));

        mockMvc.perform(get("/api/v1/vehicle-types/electric-car"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.labels.de").value("Elektroauto"))
                .andExpect(jsonPath("$.attributeSchema[*].key", hasItems("range_km", "drivetrain")));
    }

    @Test
    void createsTypeAndReadsItBack() throws Exception {
        String body = """
                {
                  "typeKey": "e-scooter",
                  "labels": {"en": "E-Scooter", "de": "E-Scooter"},
                  "attributeSchema": [
                    {"key": "max_speed_kmh", "type": "number", "unit": "km/h",
                     "labels": {"en": "Max speed", "de": "Höchstgeschwindigkeit"},
                     "required": true, "filterable": true, "filterType": "range"}
                  ]
                }
                """;

        mockMvc.perform(post("/api/v1/admin/vehicle-types")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.typeKey").value("e-scooter"));

        mockMvc.perform(get("/api/v1/vehicle-types/e-scooter"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attributeSchema[0].key").value("max_speed_kmh"));

        mockMvc.perform(get("/api/v1/vehicle-types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].typeKey", hasItems("e-scooter")));
    }

    @Test
    void rejectsInvalidAttributeSchema() throws Exception {
        String invalidType = """
                {
                  "typeKey": "bad-type",
                  "labels": {"en": "Bad", "de": "Schlecht"},
                  "attributeSchema": [
                    {"key": "weight", "type": "decimal", "labels": {"en": "Weight", "de": "Gewicht"}}
                  ]
                }
                """;
        mockMvc.perform(post("/api/v1/admin/vehicle-types")
                        .contentType(MediaType.APPLICATION_JSON).content(invalidType))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid request"));

        String duplicateKeys = """
                {
                  "typeKey": "bad-type",
                  "labels": {"en": "Bad", "de": "Schlecht"},
                  "attributeSchema": [
                    {"key": "weight", "type": "number", "labels": {"en": "Weight", "de": "Gewicht"}},
                    {"key": "weight", "type": "number", "labels": {"en": "Weight", "de": "Gewicht"}}
                  ]
                }
                """;
        mockMvc.perform(post("/api/v1/admin/vehicle-types")
                        .contentType(MediaType.APPLICATION_JSON).content(duplicateKeys))
                .andExpect(status().isBadRequest());

        String missingGermanLabel = """
                {
                  "typeKey": "bad-type",
                  "labels": {"en": "Bad", "de": "Schlecht"},
                  "attributeSchema": [
                    {"key": "weight", "type": "number", "labels": {"en": "Weight"}}
                  ]
                }
                """;
        mockMvc.perform(post("/api/v1/admin/vehicle-types")
                        .contentType(MediaType.APPLICATION_JSON).content(missingGermanLabel))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/vehicle-types/bad-type"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsDuplicateTypeKey() throws Exception {
        String body = """
                {
                  "typeKey": "electric-car",
                  "labels": {"en": "Electric Car", "de": "Elektroauto"},
                  "attributeSchema": []
                }
                """;
        mockMvc.perform(post("/api/v1/admin/vehicle-types")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void updateIsVisibleImmediatelyDespiteCaching() throws Exception {
        long id = createType("cache-probe");

        // warm the cached type list
        mockMvc.perform(get("/api/v1/vehicle-types")).andExpect(status().isOk());

        String updated = """
                {
                  "labels": {"en": "Cache Probe Updated", "de": "Cache-Probe Aktualisiert"},
                  "attributeSchema": []
                }
                """;
        mockMvc.perform(put("/api/v1/admin/vehicle-types/" + id)
                        .contentType(MediaType.APPLICATION_JSON).content(updated))
                .andExpect(status().isOk());

        // the write evicted the cache — the list must reflect the change immediately
        mockMvc.perform(get("/api/v1/vehicle-types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].labels.en", hasItems("Cache Probe Updated")));
    }

    @Test
    void deletesType() throws Exception {
        long id = createType("delete-probe");

        mockMvc.perform(delete("/api/v1/admin/vehicle-types/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/vehicle-types/delete-probe"))
                .andExpect(status().isNotFound());
    }

    private long createType(String typeKey) throws Exception {
        String body = """
                {
                  "typeKey": "%s",
                  "labels": {"en": "%s", "de": "%s"},
                  "attributeSchema": []
                }
                """.formatted(typeKey, typeKey, typeKey);
        String response = mockMvc.perform(post("/api/v1/admin/vehicle-types")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Matcher matcher = ID_PATTERN.matcher(response);
        if (!matcher.find()) {
            throw new IllegalStateException("No id in response: " + response);
        }
        return Long.parseLong(matcher.group(1));
    }
}
