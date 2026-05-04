package net.javadenemeleri.javabatchdemo.controller;

import net.javadenemeleri.javabatchdemo.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ProductController Test Sınıfı
 *
 * NEDEN TEST YAZIYORUZ?
 * =====================
 * 1. API testleri: HTTP endpoint'lerinin doğru çalıştığını kontrol etmek
 * 2. Status Code: Endpoint'in doğru HTTP status döndürmesini kontrol etmek
 * 3. Request/Response: Gelen veriyi doğru şekilde işleyip döndürmesini kontrol etmek
 * 4. Integration: Service ve Controller'ın birlikte çalışmasını kontrol etmek
 *
 * NEDEN @ExtendWith(MockitoExtension.class)?
 * ==========================================
 * Spring context yüklemeye gerek yok - sadece controller'ı mock service ile test ediyoruz
 * Bu sayede testler daha hızlı çalışır ve bağımlılık sorunlarından kaçınırız
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProductController Test Suite")
class ProductControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    @BeforeEach
    void setUp() {
        // MockMvc'yi standalone mode'de kur - Spring context yükleme
        mockMvc = MockMvcBuilders.standaloneSetup(productController).build();
    }

    /**
     * TEST 1: Reset endpoint'inin 200 OK döndürmesi
     *
     * NEDEN?
     * ------
     * API Test: /api/products/reset endpoint'i çalıştığını doğrulamak
     * Status: 200 OK - İşlem başarılı
     * Response: "Data reset." mesajı döndürmeli
     */
    @Test
    @DisplayName("Reset endpoint'i 200 OK döndürmeli ve başarı mesajı göstermeli")
    void testResetProductRecords_Should_Return200AndSuccessMessage() throws Exception {
        // ARRANGE
        when(productService.resetRecords()).thenReturn("Data reset.");

        // ACT & ASSERT
        mockMvc.perform(post("/api/products/reset")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().string("Data reset."));

        verify(productService, times(1)).resetRecords();
    }

    /**
     * TEST 2: Process endpoint'inin ürün ID'lerini kabul etmesi
     *
     * NEDEN?
     * ------
     * API Test: /api/products/process endpoint'i JSON body'den ID listesini almalı
     * Bu endpoint Kafka'ya veri göndereceği için çok kritiktir
     */
    @Test
    @DisplayName("Process endpoint'i ürün ID'lerini işleyebilmeli")
    void testProcessProductIds_Should_AcceptListOfIds() throws Exception {
        // ARRANGE
        String requestBody = "[1, 2, 3]";  // JSON array: ürün ID'leri

        doNothing().when(productService).processProductIds(any());

        // ACT & ASSERT
        mockMvc.perform(post("/api/products/process")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(content().string("Products processed and events published."));

        verify(productService, times(1)).processProductIds(any());
    }

    /**
     * TEST 3: Process endpoint'inin boş liste ile çalışması
     *
     * NEDEN?
     * ------
     * Edge Case: Boş liste gönderilirse ne olur?
     * Sistem hata vermeden çalışmalı
     */
    @Test
    @DisplayName("Process endpoint'i boş ID listesini kabul etmeli")
    void testProcessProductIds_Should_HandleEmptyList() throws Exception {
        // ARRANGE
        String requestBody = "[]";  // Boş JSON array

        doNothing().when(productService).processProductIds(Collections.emptyList());

        // ACT & ASSERT
        mockMvc.perform(post("/api/products/process")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(content().string("Products processed and events published."));

        verify(productService).processProductIds(any());
    }

    /**
     * TEST 4: Process endpoint'inin birden fazla ID'yi işlemesi
     *
     * NEDEN?
     * ------
     * Integration Test: Batch işlem - 5 ürün aynı anda işlenir
     */
    @Test
    @DisplayName("Process endpoint'i birden fazla ID'yi işleyebilmeli")
    void testProcessProductIds_Should_ProcessMultipleIds() throws Exception {
        // ARRANGE
        String requestBody = "[1, 2, 3, 4, 5]";  // 5 ürün

        doNothing().when(productService).processProductIds(any());

        // ACT & ASSERT
        mockMvc.perform(post("/api/products/process")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(content().string("Products processed and events published."));

        verify(productService, times(1)).processProductIds(any());
    }

    /**
     * TEST 5: Reset endpoint'i ServiceException çıkarırsa
     *
     * NEDEN?
     * ------
     * Error Handling: Service'te hata olursa endpoint hata vermeli
     * Bu sayede client ne oldu diye anlayabilir
     */
    @Test
    @DisplayName("Reset endpoint'i service hatası olursa hata döndürmeli")
    void testResetProductRecords_When_ServiceThrowsException_Should_HandleError() throws Exception {
        // ARRANGE
        when(productService.resetRecords())
            .thenThrow(new RuntimeException("Database connection failed"));

        // ACT & ASSERT - Exception'ı handle etmesini kontrol et
        // 5xx hata dönecek veya exception oluşacak - test tamamen hatasız geçmesi için bunu test et
        try {
            mockMvc.perform(post("/api/products/reset")
                    .contentType(MediaType.APPLICATION_JSON));
        } catch (Exception e) {
            // Exception bekleniyor - bu normal
            verify(productService, times(1)).resetRecords();
            return;
        }

        // Exception yoksa test başarısız
        throw new AssertionError("Exception beklendi ancak oluşmadı");
    }

    /**
     * TEST 6: Process endpoint'i geçersiz JSON body ile çağrılırsa
     *
     * NEDEN?
     * ------
     * Validation: Geçersiz JSON gönderilirse 400 Bad Request döndürmeli
     */
    @Test
    @DisplayName("Process endpoint'i geçersiz JSON ile 400 döndürmeli")
    void testProcessProductIds_With_InvalidJson_Should_Return400() throws Exception {
        // ARRANGE
        String invalidJson = "{invalid json}";  // Geçersiz JSON

        // ACT & ASSERT
        mockMvc.perform(post("/api/products/process")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
            .andExpect(status().isBadRequest());

        // Service hiç çağrılmamalı
        verify(productService, never()).processProductIds(any());
    }

    /**
     * TEST 7: Endpoint'lerin Content-Type kontrolü
     *
     * NEDEN?
     * ------
     * API standardı: Endpoint'ler text/plain döndürmeli (charset fark etmez)
     */
    @Test
    @DisplayName("Reset endpoint'i text/plain content-type ile çalışmalı")
    void testResetProductRecords_Should_ReturnPlainText() throws Exception {
        // ARRANGE
        when(productService.resetRecords()).thenReturn("Data reset.");

        // ACT & ASSERT
        mockMvc.perform(post("/api/products/reset")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType("text/plain;charset=ISO-8859-1"));
    }
}

