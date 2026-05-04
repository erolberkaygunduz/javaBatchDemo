package net.javadenemeleri.javabatchdemo.controller;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/redis")
public class RedisController {

    private final RedisTemplate<String, String> redisTemplate;

    public RedisController(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Redis'te tutulan tüm cache anahtarlarını getirir
     */
    @GetMapping("/getAllCachedProducts")
    public ResponseEntity<Set<String>> getAllCachedProducts() {
        Set<String> keys = redisTemplate.keys("*");
        return ResponseEntity.ok(keys);
    }

    /**
     * Cache değerini key'e göre getirir
     */
    @GetMapping("/getCacheValue/{key}")
    public ResponseEntity<Object> getCacheValue(@PathVariable String key) {
        Object value = redisTemplate.opsForValue().get(key);
        if (value != null) {
            return ResponseEntity.ok(value);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Belirli bir cache'i key'e göre siler
     */
    @DeleteMapping("/deleteCache/{key}")
    public ResponseEntity<String> deleteCache(@PathVariable String key) {
        Boolean deleted = redisTemplate.delete(key);
        if (deleted) {
            return ResponseEntity.ok("Cache başarıyla silindi: " + key);
        }
        return ResponseEntity.badRequest().body("Cache silinirken hata oluştu: " + key);
    }

    /**
     * Belirli bir pattern'e uyan tüm cache'leri siler
     */
    @DeleteMapping("/deleteCacheByPattern/{pattern}")
    public ResponseEntity<String> deleteCacheByPattern(@PathVariable String pattern) {
        Set<String> keys = redisTemplate.keys(pattern);
        if (!keys.isEmpty()) {
            Long deletedCount = redisTemplate.delete(keys);
            return ResponseEntity.ok("Silinen cache sayısı: " + deletedCount);
        }
        return ResponseEntity.ok("Silinecek cache bulunamadı");
    }

    /**
     * Redis'te tutulan TÜM cache'leri siler - DİKKAT! Bu işlem geri alınamaz!
     */
    @DeleteMapping("/deleteAllCaches")
    public ResponseEntity<String> deleteAllCaches() {
        try {
            Set<String> keys = redisTemplate.keys("*");
            if (!keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
            return ResponseEntity.ok("Tüm Redis cache'leri başarıyla silindi!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Cache silme işlemi başarısız: " + e.getMessage());
        }
    }

    /**
     * Redis'te kaç tane cache var kontrol eder
     */
    @GetMapping("/getCacheCount")
    public ResponseEntity<Long> getCacheCount() {
        Set<String> keys = redisTemplate.keys("*");
        return ResponseEntity.ok((long) keys.size());
    }
}
