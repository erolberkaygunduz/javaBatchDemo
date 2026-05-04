package net.javadenemeleri.javabatchdemo.service;

import net.javadenemeleri.javabatchdemo.entity.Product;
import net.javadenemeleri.javabatchdemo.respository.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository repository;
    private final KafkaTemplate kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topicName;

    public ProductService(ProductRepository productRepository, KafkaTemplate kafkaTemplate,
                          ObjectMapper objectMapper,@Value("${product.discount.update.topic}") String topicName) {
        this.repository = productRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topicName = topicName;
    }

    public String resetRecords(){
        repository.findAll()
                .forEach(product -> {
                    product.setIsOfferApplied(0);
                    product.setPriceAfterDiscount(product.getPrice());
                    product.setDiscountPercentage(0);
                    repository.save(product);
                });
        return "Data reset.";
    }

    public void processProductIds(List<Long> productIds){
        productIds.parallelStream()
                .forEach(this::fetchUpdateAndPublish);
    }

    private void fetchUpdateAndPublish(Long productId){

        Product product = repository.findById(productId)
                .orElseThrow(()->new IllegalArgumentException("ProductId sistemde yok."));

        //update discount properties
        updateDiscountedPrice(product);

        //save to DB
        repository.save(product);

        //kafka events
        publishProductEvent(product);
    }

    private void updateDiscountedPrice(Product product) {

        double price = product.getPrice();

        int discountPercentage = (price >= 1000) ? 10 : (price > 500 ? 5 : 0);

        double priceAfterDiscount = price - (price * discountPercentage / 100);

        if (discountPercentage > 0) {
            product.setIsOfferApplied(1);
        }
        product.setDiscountPercentage(discountPercentage);
        product.setPriceAfterDiscount(priceAfterDiscount);
    }

    private void publishProductEvent(Product product) {
        try {
            String productJson = objectMapper.writeValueAsString(product);
            kafkaTemplate.send(topicName, productJson);
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert product to JSON", e);
        }
    }

    public List<Long> getProductIds(){
        return repository.findAll()
                .stream()
                .map(Product::getId)
                .collect(Collectors.toList());
    }


}
