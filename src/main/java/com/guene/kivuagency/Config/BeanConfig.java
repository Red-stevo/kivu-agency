package com.guene.kivuagency.Config;

import com.guene.kivuagency.entity.PricingConfig;
import com.guene.kivuagency.repository.PricingConfigRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class BeanConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    CommandLineRunner initPricing(PricingConfigRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.saveAll(List.of(
                        new PricingConfig("BASE_FARE", new BigDecimal("2.00")),
                        new PricingConfig("PRICE_PER_KG", new BigDecimal("0.50")),
                        new PricingConfig("PRICE_PER_KM", new BigDecimal("1.00"))
                ));
            }
        };
    }
}
