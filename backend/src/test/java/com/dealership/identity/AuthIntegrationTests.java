package com.dealership.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dealership.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;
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
class AuthIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void publicReadsNeedNoAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/vehicle-types")).andExpect(status().isOk());
    }

    @Test
    void adminEndpointsRequireAdminRole() throws Exception {
        // unauthenticated → 401
        mockMvc.perform(post("/api/v1/admin/vehicle-types")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());

        // authenticated customer → 403
        Cookie customer = loginCookie("customer1@example.de", "password123", true);
        mockMvc.perform(post("/api/v1/admin/vehicle-types").cookie(customer)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());

        // admin → passes security (fails bean validation with 400, not 401/403)
        Cookie admin = loginCookie("admin@dealership.de", "admin123", false);
        mockMvc.perform(post("/api/v1/admin/vehicle-types").cookie(admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registersLogsInAndReadsOwnUser() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"me@example.de\", \"password\": \"password123\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("CUSTOMER"));

        // duplicate registration → 409
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"me@example.de\", \"password\": \"password123\"}"))
                .andExpect(status().isConflict());

        Cookie cookie = loginCookie("me@example.de", "password123", false);

        mockMvc.perform(get("/api/v1/auth/me").cookie(cookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("me@example.de"))
                .andExpect(jsonPath("$.role").value("CUSTOMER"));

        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsInvalidCredentials() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"admin@dealership.de\", \"password\": \"wrong-password\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logoutClearsTheCookie() throws Exception {
        String setCookie = mockMvc.perform(post("/api/v1/auth/logout"))
                .andExpect(status().isNoContent())
                .andExpect(header().exists("Set-Cookie"))
                .andReturn().getResponse().getHeader("Set-Cookie");
        assertThat(setCookie).contains("accessToken=");
        assertThat(setCookie).contains("Max-Age=0");
    }

    private Cookie loginCookie(String email, String password, boolean registerFirst) throws Exception {
        if (registerFirst) {
            mockMvc.perform(post("/api/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"email\": \"%s\", \"password\": \"%s\"}".formatted(email, password)));
        }
        String setCookie = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"%s\", \"password\": \"%s\"}".formatted(email, password)))
                .andExpect(status().isOk())
                .andExpect(header().exists("Set-Cookie"))
                .andReturn().getResponse().getHeader("Set-Cookie");

        assertThat(setCookie).contains("HttpOnly");
        assertThat(setCookie).contains("SameSite=Lax");

        String token = setCookie.split("accessToken=")[1].split(";")[0];
        assertThat(token).isNotBlank();
        return new Cookie("accessToken", token);
    }
}
