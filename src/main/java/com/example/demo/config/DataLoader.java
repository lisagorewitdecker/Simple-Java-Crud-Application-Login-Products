package com.example.demo.config;

import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.List;

@Configuration
public class DataLoader {

    private static final Logger logger = LoggerFactory.getLogger(DataLoader.class);

    @Bean
    CommandLineRunner loadInitialData(ProductRepository repository) {
        return args -> {
            ObjectMapper objectMapper = new ObjectMapper();
            try (InputStream inputStream = getClass().getResourceAsStream("/products.json")) {
                if (inputStream != null && repository.count() == 0) {
                    List<Product> products = objectMapper.readValue(inputStream, new TypeReference<List<Product>>() {});
                    repository.saveAll(products);
                    logger.info("Products loaded from products.json");
                }
            } catch (Exception e) {
                logger.warn("No initial data loaded from products.json", e);
            }
        };
    }
}