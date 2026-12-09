package com.example.wms;

import com.example.wms.dto.ItemResponse;
import com.example.wms.security.JwtService;
import com.example.wms.security.SecurityConfig;
import com.example.wms.service.ItemService;
import com.example.wms.service.NotFoundException;
import com.example.wms.web.ItemController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ItemController.class)          // only the web layer: controller, advice, filters, security
@Import(SecurityConfig.class)
class ItemControllerWebMvcTest {

    @Autowired MockMvc mvc;
    @MockitoBean ItemService itemService;  // fake service: no database involved
    @MockitoBean JwtService jwtService;    // SecurityConfig needs one

    @Test
    void getIsPublicAndReturnsJson() throws Exception {
        when(itemService.getBySku("SKU-100"))
            .thenReturn(new ItemResponse(1L, "SKU-100", "Pallet jack", new BigDecimal("349.00")));

        mvc.perform(get("/api/items/SKU-100"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.name").value("Pallet jack"))
           .andExpect(jsonPath("$.unitPrice").value(349.00));
    }

    @Test
    void unknownSkuGives404() throws Exception {
        when(itemService.getBySku("NOPE")).thenThrow(new NotFoundException("No item with SKU NOPE"));
        mvc.perform(get("/api/items/NOPE"))
           .andExpect(status().isNotFound())
           .andExpect(jsonPath("$.message").value("No item with SKU NOPE"));
    }

    @Test
    void createWithoutTokenGives401() throws Exception {
        mvc.perform(post("/api/items").contentType(MediaType.APPLICATION_JSON)
                .content("{\"sku\":\"X\",\"name\":\"Y\",\"unitPrice\":1}"))
           .andExpect(status().isUnauthorized());
        verifyNoInteractions(itemService);
    }

    @Test
    @WithMockUser(roles = "USER")
    void createAsUserGives403() throws Exception {
        mvc.perform(post("/api/items").contentType(MediaType.APPLICATION_JSON)
                .content("{\"sku\":\"X\",\"name\":\"Y\",\"unitPrice\":1}"))
           .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void invalidBodyGives400WithFieldErrors() throws Exception {
        mvc.perform(post("/api/items").contentType(MediaType.APPLICATION_JSON)
                .content("{\"sku\":\"\",\"name\":\"Y\",\"unitPrice\":-5}"))
           .andExpect(status().isBadRequest())
           .andExpect(jsonPath("$.fieldErrors.sku").exists())
           .andExpect(jsonPath("$.fieldErrors.unitPrice").exists());
        verify(itemService, never()).create(any());
    }
}
