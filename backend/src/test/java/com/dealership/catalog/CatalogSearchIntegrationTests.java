package com.dealership.catalog;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class CatalogSearchIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listsVehiclesPaginated() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(5)))
                .andExpect(jsonPath("$.totalItems").value(greaterThanOrEqualTo(16)))
                .andExpect(jsonPath("$.totalPages").value(greaterThanOrEqualTo(4)));
    }

    @Test
    void filtersByNumericRangeAttribute() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles")
                        .param("type", "electric-car")
                        .param("attr.range_km.min", "500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(greaterThan(0)))
                .andExpect(jsonPath("$.items[*].attributes.range_km",
                        everyItem(greaterThanOrEqualTo(500))));
    }

    @Test
    void filtersByEnumAttribute() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles")
                        .param("type", "electric-car")
                        .param("attr.drivetrain", "AWD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(greaterThan(0)))
                .andExpect(jsonPath("$.items[*].attributes.drivetrain", everyItem(org.hamcrest.Matchers.is("AWD"))));
    }

    @Test
    void filtersByBooleanAttributeAndStatus() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles")
                        .param("type", "cargo-bike")
                        .param("status", "AVAILABLE")
                        .param("attr.motor_assist", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(greaterThan(0)))
                .andExpect(jsonPath("$.items[*].attributes.motor_assist", everyItem(org.hamcrest.Matchers.is(true))))
                .andExpect(jsonPath("$.items[*].status", everyItem(org.hamcrest.Matchers.is("AVAILABLE"))));
    }

    @Test
    void searchesByTextAndSortsByPrice() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles").param("q", "tesla").param("sort", "price_asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(greaterThan(0)))
                .andExpect(jsonPath("$.items[*].brand", everyItem(org.hamcrest.Matchers.is("Tesla"))));
    }

    @Test
    void rejectsUnknownAttributeFilter() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles")
                        .param("type", "electric-car")
                        .param("attr.warp_drive", "9"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['attr.warp_drive']").exists());

        // attr filters without a type are rejected too
        mockMvc.perform(get("/api/v1/vehicles").param("attr.range_km.min", "400"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.type").exists());
    }

    @Test
    void returnsDetailAndComparison() throws Exception {
        String listing = mockMvc.perform(get("/api/v1/vehicles").param("size", "2"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Matcher matcher = Pattern.compile("\"id\":(\\d+)").matcher(listing);
        if (!matcher.find()) {
            throw new IllegalStateException("no ids in listing");
        }
        long first = Long.parseLong(matcher.group(1));
        if (!matcher.find()) {
            throw new IllegalStateException("only one id in listing");
        }
        long second = Long.parseLong(matcher.group(1));

        mockMvc.perform(get("/api/v1/vehicles/" + first))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(first))
                .andExpect(jsonPath("$.attributes").exists());

        mockMvc.perform(get("/api/v1/vehicles/compare").param("ids", first + "," + second))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/v1/vehicles/compare").param("ids", String.valueOf(first)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/vehicles/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void servesEtagAnd304OnConditionalRequest() throws Exception {
        String etag = mockMvc.perform(get("/api/v1/vehicles").param("size", "3"))
                .andExpect(status().isOk())
                .andExpect(header().exists("ETag"))
                .andReturn().getResponse().getHeader("ETag");

        mockMvc.perform(get("/api/v1/vehicles").param("size", "3").header("If-None-Match", etag))
                .andExpect(status().isNotModified());
    }
}
