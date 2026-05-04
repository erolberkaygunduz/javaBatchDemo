package net.javadenemeleri.javabatchdemo.respository;

import net.javadenemeleri.javabatchdemo.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product,Long> {
}
