package net.javadenemeleri.javabatchdemo.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.javadenemeleri.javabatchdemo.entity.Product;
import net.javadenemeleri.javabatchdemo.respository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ProductService Test Sınıfı
 *
 * Bu sınıf ProductService'teki tüm işlevleri test eder.
 *
 * NEDEN TEST YAZIYORUZ?
 * =====================
 * 1. Hata Bulma: Kodda hata varsa test çalışmaz ve bunu hemen fark ederiz
 * 2. Gerileme Testi: Eski kodu değiştirirken yanlışlıkla kırmadığımızı anlarız
 * 3. Dokümantasyon: Test kodları nasıl kullanılacağını gösterir
 * 4. Güven: Kodu başkasına verirken testlerin geçmesi onun "safe" olduğunu kanıtlar
 */
@DisplayName("ProductService Test Suite")
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @InjectMocks
    private ProductService productService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        // Mockito başlat - @Mock anotasyonlarını tanı
        MockitoAnnotations.openMocks(this);

        // ObjectMapper oluştur
        objectMapper = new ObjectMapper();

        // ProductService'e ObjectMapper ve topic name'i enjekt et
        ReflectionTestUtils.setField(productService, "objectMapper", objectMapper);
        ReflectionTestUtils.setField(productService, "topicName", "PRODUCT_DISCOUNT_UPDATE");
    }

    /**
     * TEST 1: Ürün fiyatı 1000'den fazla ise %10 indirim yapılması
     *
     * NEDEN?
     * ------
     * Business logic: Pahalı ürünlere daha fazla indirim veriyoruz
     * 1000 TL üzeri ürünler %10 indirim alır
     */
    @Test
    @DisplayName("Fiyat 1000+ olunca %10 indirim uygulanmalı")
    void testDiscountPercentage_When_PriceIsGreaterThan1000_Should_Apply10Percent() {
        // ARRANGE (Hazırlık)
        Product product = new Product();
        product.setId(1L);
        product.setName("iPhone");
        product.setPrice(1500.0); // 1000'den fazla
        product.setIsOfferApplied(0);
        product.setDiscountPercentage(0);
        product.setPriceAfterDiscount(1500.0);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(kafkaTemplate.send(anyString(), anyString())).thenReturn(null);

        // ACT (İşlem)
        productService.processProductIds(Arrays.asList(1L));

        // ASSERT (Doğrulama)
        verify(productRepository).findById(1L);
        verify(productRepository).save(any(Product.class));

        // Capture edilen ürün kontrol et
        assertEquals(10, product.getDiscountPercentage(), "İndirim %10 olmalı");
        assertEquals(1, product.getIsOfferApplied(), "İndirim bayrağı 1 olmalı");
        assertEquals(1350.0, product.getPriceAfterDiscount(), 0.01, "1500 * 0.9 = 1350 olmalı");
    }

    /**
     * TEST 2: Ürün fiyatı 500-1000 arasında ise %5 indirim yapılması
     *
     * NEDEN?
     * ------
     * Business logic: Orta fiyatlı ürünlere orta indirim veriyoruz
     */
    @Test
    @DisplayName("Fiyat 500-1000 arasında olunca %5 indirim uygulanmalı")
    void testDiscountPercentage_When_PriceIsBetween500And1000_Should_Apply5Percent() {
        // ARRANGE
        Product product = new Product();
        product.setId(2L);
        product.setName("Laptop");
        product.setPrice(750.0); // 500-1000 arası
        product.setIsOfferApplied(0);
        product.setDiscountPercentage(0);
        product.setPriceAfterDiscount(750.0);

        when(productRepository.findById(2L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(kafkaTemplate.send(anyString(), anyString())).thenReturn(null);

        // ACT
        productService.processProductIds(Arrays.asList(2L));

        // ASSERT
        assertEquals(5, product.getDiscountPercentage(), "İndirim %5 olmalı");
        assertEquals(1, product.getIsOfferApplied(), "İndirim bayrağı 1 olmalı");
        assertEquals(712.5, product.getPriceAfterDiscount(), 0.01, "750 * 0.95 = 712.5 olmalı");
    }

    /**
     * TEST 3: Ürün fiyatı 500'den az ise indirim yapılmaması
     *
     * NEDEN?
     * ------
     * Business logic: Ucuz ürünlere indirim vermiyor şirket
     */
    @Test
    @DisplayName("Fiyat 500 altında olunca indirim yapılmamalı")
    void testDiscountPercentage_When_PriceLessThan500_Should_NotApplyDiscount() {
        // ARRANGE
        Product product = new Product();
        product.setId(3L);
        product.setName("Mouse");
        product.setPrice(100.0); // 500'den az
        product.setIsOfferApplied(0);
        product.setDiscountPercentage(0);
        product.setPriceAfterDiscount(100.0);

        when(productRepository.findById(3L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(kafkaTemplate.send(anyString(), anyString())).thenReturn(null);

        // ACT
        productService.processProductIds(Arrays.asList(3L));

        // ASSERT
        assertEquals(0, product.getDiscountPercentage(), "İndirim yok olmalı");
        assertEquals(0, product.getIsOfferApplied(), "İndirim bayrağı 0 olmalı");
        assertEquals(100.0, product.getPriceAfterDiscount(), 0.01, "Fiyat değişmemeli");
    }

    /**
     * TEST 4: Reset işleminin tüm ürünleri sıfırlaması
     *
     * NEDEN?
     * ------
     * Reset işlemi: Tüm indirim bilgilerini sıfırlayıp original haline döndürme
     * Bu çok önemli çünkü yanlış yapılırsa veri kaybı olabilir
     */
    @Test
    @DisplayName("Reset işlemi tüm ürünleri sıfırlamalı")
    void testResetRecords_Should_ResetAllProducts() {
        // ARRANGE
        Product product1 = new Product(1L, "iPhone", "Electronics", 1500.0, 1, 10, 1350.0);
        Product product2 = new Product(2L, "Laptop", "Electronics", 750.0, 1, 5, 712.5);

        when(productRepository.findAll()).thenReturn(Arrays.asList(product1, product2));
        when(productRepository.save(any(Product.class))).thenReturn(null);

        // ACT
        String result = productService.resetRecords();

        // ASSERT
        assertEquals("Data reset.", result, "Reset mesajı doğru olmalı");
        verify(productRepository).findAll();
        verify(productRepository, times(2)).save(any(Product.class));

        // Ürünlerin sıfırlandığını kontrol et
        assertEquals(0, product1.getIsOfferApplied());
        assertEquals(0, product1.getDiscountPercentage());
        assertEquals(product1.getPrice(), product1.getPriceAfterDiscount());
    }

    /**
     * TEST 5: Kafka'ya mesaj gönderimi
     *
     * NEDEN?
     * ------
     * Kafka integration çok kritiktir - mesaj gönderilmezse sistem işlevsel değildir
     * JSON serializasyon da kontrol etmeliyiz
     */
    @Test
    @DisplayName("Ürün bilgisi Kafka'ya JSON formatında gönderilmeli")
    void testPublishProductEvent_Should_SendMessageToKafka() throws Exception {
        // ARRANGE
        Product product = new Product(1L, "iPhone", "Electronics", 1500.0, 1, 10, 1350.0);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(kafkaTemplate.send(anyString(), anyString())).thenReturn(null);

        // ACT
        productService.processProductIds(Arrays.asList(1L));

        // ASSERT
        // Kafka'ya "PRODUCT_DISCOUNT_UPDATE" topic'ine bir mesaj gönderildiğini kontrol et
        verify(kafkaTemplate).send(
            eq("PRODUCT_DISCOUNT_UPDATE"),
            argThat(json -> json.contains("iPhone") && json.contains("1500"))
        );
    }

    /**
     * TEST 6: Veritabanında olmayan ürün ID'si gelince hata fırlatması
     *
     * NEDEN?
     * ------
     * Error handling: Varolmayan ürüne erişilmeye çalışılırsa uygun hata vermeli
     * Bu sayede client hatayı anlayabilir
     */
    @Test
    @DisplayName("Veritabanında olmayan ürün için exception fırlatılmalı")
    void testProcessProductIds_When_ProductNotFound_Should_ThrowException() {
        // ARRANGE
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(
            IllegalArgumentException.class,
            () -> productService.processProductIds(Arrays.asList(999L)),
            "Ürün bulunamadığında exception fırlatılmalı"
        );
    }

    /**
     * TEST 7: Birden fazla ürün işlenmesi
     *
     * NEDEN?
     * ------
     * Batch işlem: Aynı anda birden fazla ürün işlenebilir
     * Parallelization sorunu olabilir - test eder
     */
    @Test
    @DisplayName("Birden fazla ürün aynı anda işlenebilmeli")
    void testProcessProductIds_When_MultipleProducts_Should_ProcessAll() {
        // ARRANGE
        Product product1 = new Product(1L, "iPhone", "Electronics", 1500.0, 0, 0, 1500.0);
        Product product2 = new Product(2L, "Laptop", "Electronics", 750.0, 0, 0, 750.0);
        Product product3 = new Product(3L, "Mouse", "Electronics", 100.0, 0, 0, 100.0);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(productRepository.findById(2L)).thenReturn(Optional.of(product2));
        when(productRepository.findById(3L)).thenReturn(Optional.of(product3));
        when(productRepository.save(any(Product.class))).thenReturn(null);
        when(kafkaTemplate.send(anyString(), anyString())).thenReturn(null);

        // ACT
        productService.processProductIds(Arrays.asList(1L, 2L, 3L));

        // ASSERT
        verify(productRepository, times(3)).save(any(Product.class));
        verify(kafkaTemplate, times(3)).send(anyString(), anyString());
    }

    /**
     * TEST 8: Ürün ID'leri listesini alma
     *
     * NEDEN?
     * ------
     * Utility method: Frontend'e ürün ID'lerini göstermek için gerekli
     */
    @Test
    @DisplayName("Tüm ürün ID'lerini döndürmeli")
    void testGetProductIds_Should_ReturnAllProductIds() {
        // ARRANGE
        Product product1 = new Product(1L, "iPhone", "Electronics", 1500.0, 0, 0, 1500.0);
        Product product2 = new Product(2L, "Laptop", "Electronics", 750.0, 0, 0, 750.0);

        when(productRepository.findAll()).thenReturn(Arrays.asList(product1, product2));

        // ACT
        List<Long> ids = productService.getProductIds();

        // ASSERT
        assertEquals(2, ids.size(), "2 ürün ID'si döndürülmeli");
        assertTrue(ids.contains(1L), "1L ID'si bulunmalı");
        assertTrue(ids.contains(2L), "2L ID'si bulunmalı");
    }
}

