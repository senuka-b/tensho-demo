package com.dealership.catalog;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dealership.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;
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
class FavoritesIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void requiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/favorites")).andExpect(status().isUnauthorized());
        mockMvc.perform(put("/api/v1/favorites/1")).andExpect(status().isUnauthorized());
    }

    @Test
    void savesListsAndRemovesFavorites() throws Exception {
        Cookie cookie = customerCookie("fav-user@example.de");
        long vehicleId = anyVehicleId();

        mockMvc.perform(put("/api/v1/favorites/" + vehicleId).cookie(cookie))
                .andExpect(status().isNoContent());
        // idempotent
        mockMvc.perform(put("/api/v1/favorites/" + vehicleId).cookie(cookie))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/favorites/ids").cookie(cookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$", hasItem((int) vehicleId)));

        mockMvc.perform(get("/api/v1/favorites").cookie(cookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(vehicleId))
                .andExpect(jsonPath("$[0].attributes").exists());

        mockMvc.perform(delete("/api/v1/favorites/" + vehicleId).cookie(cookie))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/favorites/ids").cookie(cookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void rejectsUnknownVehicle() throws Exception {
        Cookie cookie = customerCookie("fav-user2@example.de");
        mockMvc.perform(put("/api/v1/favorites/999999").cookie(cookie))
                .andExpect(status().isNotFound());
    }

    private long anyVehicleId() throws Exception {
        String listing = mockMvc.perform(get("/api/v1/vehicles").param("size", "1"))
                .andReturn().getResponse().getContentAsString();
        Matcher matcher = Pattern.compile("\"id\":(\\d+)").matcher(listing);
        if (!matcher.find()) {
            throw new IllegalStateException("no vehicles seeded");
        }
        return Long.parseLong(matcher.group(1));
    }

    private Cookie customerCookie(String email) throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\": \"%s\", \"password\": \"password123\"}".formatted(email)));
        String setCookie = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"%s\", \"password\": \"password123\"}".formatted(email)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getHeader("Set-Cookie");
        return new Cookie("accessToken", setCookie.split("accessToken=")[1].split(";")[0]);
    }
}
