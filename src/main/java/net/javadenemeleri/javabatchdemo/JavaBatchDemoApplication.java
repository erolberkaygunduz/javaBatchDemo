package net.javadenemeleri.javabatchdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class JavaBatchDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(JavaBatchDemoApplication.class, args);
    }

}
