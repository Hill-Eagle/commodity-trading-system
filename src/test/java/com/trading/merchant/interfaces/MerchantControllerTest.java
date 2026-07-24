package com.trading.merchant.interfaces;

import com.trading.merchant.application.MerchantApplicationService;
import com.trading.merchant.domain.MerchantAccount;
import com.trading.merchant.domain.Product;
import com.trading.shared.domain.Money;
import com.trading.shared.domain.Sku;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * MerchantController Web 层测试
 *
 * @WebMvcTest + @MockBean 隔离 Service 层，只测 HTTP 接口契约。
 */
@WebMvcTest(MerchantController.class)
class MerchantControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private MerchantApplicationService merchantService;

    @Test
    void shouldCreateMerchant() throws Exception {
        UUID id = UUID.randomUUID();
        when(merchantService.createMerchant("ACME")).thenReturn(new MerchantAccount(id, "ACME"));

        mockMvc.perform(post("/api/merchants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"ACME\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.merchantId").value(id.toString()));
    }

    @Test
    void shouldGetMerchant() throws Exception {
        UUID id = UUID.randomUUID();
        when(merchantService.getMerchant(id)).thenReturn(new MerchantAccount(id, "ACME"));

        mockMvc.perform(get("/api/merchants/{merchantId}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("ACME"));
    }

    @Test
    void shouldAddProduct() throws Exception {
        UUID mid = UUID.randomUUID();
        UUID pid = UUID.randomUUID();
        when(merchantService.addProduct(eq(mid), eq("SKU-001"), eq("Widget"), eq(new Money(100)), eq(50)))
                .thenReturn(new Product(pid, mid, new Sku("SKU-001"), "Widget", new Money(100), 50));

        mockMvc.perform(post("/api/merchants/{merchantId}/products", mid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"SKU-001\",\"name\":\"Widget\",\"price\":100,\"quantity\":50}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.productId").value(pid.toString()));
    }

    @Test
    void shouldAddStock() throws Exception {
        UUID pid = UUID.randomUUID();
        when(merchantService.addStock(pid, 10))
                .thenReturn(new Product(pid, UUID.randomUUID(), new Sku("S"), "N", new Money(10), 20));

        mockMvc.perform(post("/api/merchants/products/{productId}/stock", pid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(20));
    }

    @Test
    void shouldGetProduct() throws Exception {
        UUID pid = UUID.randomUUID();
        when(merchantService.getProduct(pid))
                .thenReturn(new Product(pid, UUID.randomUUID(), new Sku("S"), "Test", new Money(25), 5));

        mockMvc.perform(get("/api/merchants/products/{productId}", pid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("S"));
    }
}
