package com.dealership.inventory;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
class VehicleCrudIntegrationTests {

    private static final Pattern ID_PATTERN = Pattern.compile("\"id\":(\\d+)");

    private static final String VALID_E_CAR = """
            {
              "typeKey": "electric-car",
              "brand": "Tesla",
              "model": "Model 3 Test",
              "year": 2024,
              "priceCents": 4299000,
              "attributes": {
                "range_km": 513, "battery_kwh": 60, "drivetrain": "RWD", "seats": 5
              }
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createsVehicleWithSchemaConformingAttributes() throws Exception {
        mockMvc.perform(post("/api/v1/admin/vehicles")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_E_CAR))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.typeKey").value("electric-car"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"))
                .andExpect(jsonPath("$.version").value(0))
                .andExpect(jsonPath("$.attributes.range_km").value(513));
    }

    @Test
    void rejectsAttributesViolatingTheTypeSchema() throws Exception {
        String body = """
                {
                  "typeKey": "electric-car",
                  "brand": "Test",
                  "model": "Invalid",
                  "year": 2024,
                  "priceCents": 1000000,
                  "attributes": {
                    "range_km": "far",
                    "drivetrain": "HOVER",
                    "cargo_capacity_kg": 100,
                    "seats": 5
                  }
                }
                """;
        mockMvc.perform(post("/api/v1/admin/vehicles")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['attributes.range_km']").value("must be a number"))
                .andExpect(jsonPath("$.errors['attributes.drivetrain']").exists())
                .andExpect(jsonPath("$.errors['attributes.cargo_capacity_kg']")
                        .value("unknown attribute for this vehicle type"))
                .andExpect(jsonPath("$.errors['attributes.battery_kwh']")
                        .value("required attribute is missing"));
    }

    @Test
    void rejectsUnknownVehicleType() throws Exception {
        String body = """
                {
                  "typeKey": "hovercraft",
                  "brand": "Test",
                  "model": "Unknown",
                  "year": 2024,
                  "priceCents": 1000000,
                  "attributes": {}
                }
                """;
        mockMvc.perform(post("/api/v1/admin/vehicles")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.typeKey").value("unknown vehicle type"));
    }

    @Test
    void staleVersionIsRejectedWithConflict() throws Exception {
        long id = createVehicle();

        String staleUpdate = """
                {
                  "version": 99,
                  "brand": "Tesla",
                  "model": "Model 3 Stale",
                  "year": 2024,
                  "priceCents": 4199000,
                  "attributes": {"range_km": 513, "battery_kwh": 60, "drivetrain": "RWD", "seats": 5}
                }
                """;
        mockMvc.perform(put("/api/v1/admin/vehicles/" + id)
                        .contentType(MediaType.APPLICATION_JSON).content(staleUpdate))
                .andExpect(status().isConflict());

        String freshUpdate = """
                {
                  "version": 0,
                  "brand": "Tesla",
                  "model": "Model 3 Updated",
                  "year": 2024,
                  "priceCents": 4199000,
                  "attributes": {"range_km": 513, "battery_kwh": 60, "drivetrain": "RWD", "seats": 5}
                }
                """;
        mockMvc.perform(put("/api/v1/admin/vehicles/" + id)
                        .contentType(MediaType.APPLICATION_JSON).content(freshUpdate))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value("Model 3 Updated"))
                .andExpect(jsonPath("$.version").value(1));
    }

    @Test
    void enforcesStatusLifecycle() throws Exception {
        long id = createVehicle();

        mockMvc.perform(patch("/api/v1/admin/vehicles/" + id + "/status")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\": \"RESERVED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESERVED"));

        mockMvc.perform(patch("/api/v1/admin/vehicles/" + id + "/status")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\": \"SOLD\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SOLD"));

        // SOLD is terminal — reactivating a sold vehicle is a conflict
        mockMvc.perform(patch("/api/v1/admin/vehicles/" + id + "/status")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\": \"AVAILABLE\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void deletesVehicle() throws Exception {
        long id = createVehicle();

        mockMvc.perform(delete("/api/v1/admin/vehicles/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/v1/admin/vehicles/" + id))
                .andExpect(status().isNotFound());
    }

    private long createVehicle() throws Exception {
        String response = mockMvc.perform(post("/api/v1/admin/vehicles")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_E_CAR))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Matcher matcher = ID_PATTERN.matcher(response);
        if (!matcher.find()) {
            throw new IllegalStateException("No id in response: " + response);
        }
        return Long.parseLong(matcher.group(1));
    }
}
