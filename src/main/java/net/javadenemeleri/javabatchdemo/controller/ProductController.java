package net.javadenemeleri.javabatchdemo.controller;

import net.javadenemeleri.javabatchdemo.entity.Product;
import net.javadenemeleri.javabatchdemo.service.ProductService;
import net.javadenemeleri.javabatchdemo.service.ProductServiceV2;
import net.javadenemeleri.javabatchdemo.service.ProductServiceV3;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService productService;
    private final ProductServiceV2 productServiceV2;
    private final ProductServiceV3 productServiceV3;

    public ProductController(ProductService productService, ProductServiceV2 productServiceV2, ProductServiceV3 productServiceV3) {
        this.productService = productService;
        this.productServiceV2 = productServiceV2;
        this.productServiceV3 = productServiceV3;
    }

    //this endpoint for data reset
    @PostMapping("/reset")
    public ResponseEntity<String> resetProductRecords() {
        String response = productService.resetRecords();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/process")
    public ResponseEntity<String> processProductIds(@RequestBody List<Long> productIds) {
        productService.processProductIds(productIds);
        return ResponseEntity.ok("Products processed and events published.");
    }

    @PostMapping("/process/v2")
    public ResponseEntity<String> processProductIdsV2(@RequestBody List<Long> productIds) {
        productServiceV2.executeProductIds(productIds);
        return ResponseEntity.ok("Products processed and events published.");
    }

    @PostMapping("/process/v3")
    public ResponseEntity<String> processProductIdsV3(@RequestBody List<Long> productIds) {
        productServiceV3.doTheJob(productIds);
        return ResponseEntity.ok("Products processed and events published.");
    }

    @GetMapping("/ids")
    public ResponseEntity<List<Product>> getProductIds() {
        List<Product> products = productServiceV3.getProductIds();
        return ResponseEntity.ok(products);
    }

}
