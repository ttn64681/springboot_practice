package com.example.wms;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest                            // the whole app: real services, real JPA, real security
@AutoConfigureMockMvc
class StockFlowIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private String login(String user, String pass) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + user + "\",\"password\":\"" + pass + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(body).get("token").asText();
    }

    private static String move(String sku, String wh, int qty) {
        return "{\"sku\":\"" + sku + "\",\"warehouseCode\":\"" + wh + "\",\"quantity\":" + qty + "}";
    }

    @Test
    void receiveThenPickThenOverPick() throws Exception {
        String admin = login("admin", "admin123");
        String picker = login("picker", "picker123");

        mvc.perform(post("/api/stock/receive").header("Authorization", admin)
                .contentType(MediaType.APPLICATION_JSON).content(move("SKU-200", "ATL1", 10)))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.quantity").value(10));

        mvc.perform(post("/api/stock/pick").header("Authorization", picker)
                .contentType(MediaType.APPLICATION_JSON).content(move("SKU-200", "ATL1", 4)))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.quantity").value(6));

        mvc.perform(post("/api/stock/pick").header("Authorization", picker)
                .contentType(MediaType.APPLICATION_JSON).content(move("SKU-200", "ATL1", 50)))
           .andExpect(status().isConflict())
           .andExpect(jsonPath("$.message").value("Only 6 of SKU-200 in ATL1, requested 50"));

        mvc.perform(get("/api/stock/warehouse/ATL1").header("Authorization", picker))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$[0].sku").value("SKU-200"))
           .andExpect(jsonPath("$[0].quantity").value(6));
    }

    @Test
    void securityRules() throws Exception {
        String picker = login("picker", "picker123");

        mvc.perform(post("/api/stock/receive").header("Authorization", picker)
                .contentType(MediaType.APPLICATION_JSON).content(move("SKU-100", "ATL1", 1)))
           .andExpect(status().isForbidden());                       // logged in, wrong role

        mvc.perform(get("/api/stock/totals"))
           .andExpect(status().isUnauthorized());                    // no token

        mvc.perform(get("/api/stock/totals").header("Authorization", "Bearer not.a.jwt"))
           .andExpect(status().isUnauthorized());                    // forged token

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin\",\"password\":\"wrong\"}"))
           .andExpect(status().isUnauthorized());

        mvc.perform(get("/api/items?q=scan"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.content[0].sku").value("SKU-300"))
           .andExpect(jsonPath("$.totalElements").value(1));
    }
}
