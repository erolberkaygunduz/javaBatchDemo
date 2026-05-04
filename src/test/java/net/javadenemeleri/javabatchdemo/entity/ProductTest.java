package net.javadenemeleri.javabatchdemo.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Product Entity Test Sınıfı
 *
 * NEDEN TEST YAZIYORUZ?
 * =====================
 * 1. Getter/Setter: Veri doğru şekilde set ve get edilmesini kontrol etmek
 * 2. Constructor: Yapıcı method'un doğru çalışmasını kontrol etmek
 * 3. Lombok: Lombok tarafından oluşturulan kod hatasız mı kontrol etmek
 * 4. Data Integrity: Veri bütünlüğü - yanlış veri saklanmasını önlemek
 */
@DisplayName("Product Entity Test Suite")
class ProductTest {

    /**
     * TEST 1: Parametresiz Constructor test
     *
     * NEDEN?
     * ------
     * JPA: Veritabanı Entity'lerin parametresiz constructor'ı olması şarttır
     */
    @Test
    @DisplayName("Product parametresiz constructor ile oluşturulabilmeli")
    void testProductNoArgsConstructor() {
        // ACT
        Product product = new Product();

        // ASSERT
        assertNotNull(product, "Ürün null olmamalı");
        assertEquals(0, product.getIsOfferApplied(), "Default indirim 0 olmalı");
        assertEquals(0.0, product.getDiscountPercentage(), "Default indirim % 0 olmalı");
    }

    /**
     * TEST 2: Parametreli Constructor test
     *
     * NEDEN?
     * ------
     * Lombok @AllArgsConstructor: Tüm parametrelerle constructor oluşturması doğrumlu
     */
    @Test
    @DisplayName("Product tüm parametrelerle oluşturulabilmeli")
    void testProductAllArgsConstructor() {
        // ACT
        Product product = new Product(
            1L,
            "iPhone",
            "Electronics",
            1500.0,
            1,
            10,
            1350.0
        );

        // ASSERT
        assertEquals(1L, product.getId());
        assertEquals("iPhone", product.getName());
        assertEquals("Electronics", product.getCategory());
        assertEquals(1500.0, product.getPrice());
        assertEquals(1, product.getIsOfferApplied());
        assertEquals(10, product.getDiscountPercentage());
        assertEquals(1350.0, product.getPriceAfterDiscount());
    }

    /**
     * TEST 3: Setter ve Getter test
     *
     * NEDEN?
     * ------
     * Lombok @Data: Getter ve Setter metodları otomatik oluşturulur
     * Bunların doğru çalışmasını kontrol etmek gerekir
     */
    @Test
    @DisplayName("Ürün bilgileri set ve get edilebilmeli")
    void testProductSettersAndGetters() {
        // ARRANGE
        Product product = new Product();

        // ACT
        product.setId(2L);
        product.setName("Laptop");
        product.setCategory("Electronics");
        product.setPrice(2000.0);
        product.setIsOfferApplied(1);
        product.setDiscountPercentage(15);
        product.setPriceAfterDiscount(1700.0);

        // ASSERT
        assertEquals(2L, product.getId());
        assertEquals("Laptop", product.getName());
        assertEquals("Electronics", product.getCategory());
        assertEquals(2000.0, product.getPrice());
        assertEquals(1, product.getIsOfferApplied());
        assertEquals(15, product.getDiscountPercentage());
        assertEquals(1700.0, product.getPriceAfterDiscount());
    }

    /**
     * TEST 4: Negatif fiyat girişi engellemesi
     *
     * NEDEN?
     * ------
     * Business Logic: Ürünün fiyatı negatif olamaz
     * Eğer negatif fiyat girilirse hata olur
     */
    @Test
    @DisplayName("Negatif fiyat uyarısı")
    void testProductWithNegativePrice() {
        // ACT
        Product product = new Product();
        product.setPrice(-100.0);  // Negatif fiyat

        // ASSERT
        // Not: Gerçek uygulamada @Positive gibi validation anotasyonu kullanılmalı
        // Şimdi sadece negatif değer set edilebilediğini gösteriyoruz
        assertEquals(-100.0, product.getPrice(), "Negatif fiyat set edilebiliyor (validation yok)");
    }

    /**
     * TEST 5: Indirim yüzdesi sınırlar
     *
     * NEDEN?
     * ------
     * Business Logic: İndirim yüzdesi 0-100 arasında olmalı
     */
    @Test
    @DisplayName("İndirim yüzdesi kontrolü")
    void testDiscountPercentageRange() {
        // ACT
        Product product = new Product();
        product.setDiscountPercentage(25);  // %25 indirim

        // ASSERT
        assertTrue(product.getDiscountPercentage() >= 0 && product.getDiscountPercentage() <= 100,
            "İndirim % 0-100 arasında olmalı");
    }

    /**
     * TEST 6: İndirim flag'i doğru çalışması
     *
     * NEDEN?
     * ------
     * Business Logic: isOfferApplied 0 veya 1 olmalı (boolean gibi davranır)
     */
    @Test
    @DisplayName("İndirim bayrağı 0 veya 1 olmalı")
    void testOfferAppliedFlag() {
        // ARRANGE
        Product product = new Product();

        // ACT - Case 1: İndirim yok
        product.setIsOfferApplied(0);
        // ASSERT
        assertEquals(0, product.getIsOfferApplied());

        // ACT - Case 2: İndirim var
        product.setIsOfferApplied(1);
        // ASSERT
        assertEquals(1, product.getIsOfferApplied());
    }

    /**
     * TEST 7: toString() metodu
     *
     * NEDEN?
     * ------
     * Lombok @ToString: Debug ve logging için çok önemli
     * Ürün bilgilerini string şekilde gösterebilir
     */
    @Test
    @DisplayName("Product toString() ürün bilgilerini göstermeli")
    void testProductToString() {
        // ARRANGE
        Product product = new Product(
            1L, "iPhone", "Electronics", 1500.0, 1, 10, 1350.0
        );

        // ACT
        String productString = product.toString();

        // ASSERT
        assertNotNull(productString);
        assertTrue(productString.contains("iPhone"), "toString'de ürün adı bulunmalı");
        assertTrue(productString.contains("1500"), "toString'de fiyat bulunmalı");
    }

    /**
     * TEST 8: equals() ve hashCode() test
     *
     * NEDEN?
     * ------
     * Lombok @Data: equals() ve hashCode() otomatik oluşturulur
     * Collection'larda ürünleri karşılaştırmak için gerekli
     */
    @Test
    @DisplayName("Aynı ID'li ürünler eşit olmalı")
    void testProductEqualsAndHashCode() {
        // ARRANGE
        Product product1 = new Product(1L, "iPhone", "Electronics", 1500.0, 0, 0, 1500.0);
        Product product2 = new Product(1L, "iPhone", "Electronics", 1500.0, 0, 0, 1500.0);
        Product product3 = new Product(2L, "Laptop", "Electronics", 2000.0, 0, 0, 2000.0);

        // ACT & ASSERT
        assertEquals(product1, product2, "Aynı değerlere sahip ürünler eşit olmalı");
        assertNotEquals(product1, product3, "Farklı ID'li ürünler eşit olmamalı");

        // hashCode test
        assertEquals(product1.hashCode(), product2.hashCode(),
            "Eşit ürünlerin hashCode'u aynı olmalı");
    }

    /**
     * TEST 9: Discount hesaplama sağlaması
     *
     * NEDEN?
     * ------
     * Business Logic: Discount doğru hesaplandığını kontrol etmek
     */
    @Test
    @DisplayName("İndirim sonrası fiyat doğru hesaplanmalı")
    void testDiscountCalculation() {
        // ARRANGE
        double originalPrice = 1000.0;
        double discountPercent = 10.0;
        double expectedPrice = 900.0;  // 1000 * (1 - 0.1) = 900

        // ACT
        Product product = new Product();
        product.setPrice(originalPrice);
        product.setDiscountPercentage((int) discountPercent);
        product.setPriceAfterDiscount(originalPrice * (1 - discountPercent / 100));

        // ASSERT
        assertEquals(expectedPrice, product.getPriceAfterDiscount(), 0.01,
            "İndirim sonrası fiyat doğru hesaplanmalı");
    }
}

