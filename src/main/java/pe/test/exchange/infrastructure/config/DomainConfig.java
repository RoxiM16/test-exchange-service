package pe.test.exchange.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import pe.test.exchange.domain.service.ConversionDomainService;

@Configuration
public class DomainConfig {

    @Bean
    public ConversionDomainService conversionDomainService() {

        return new ConversionDomainService();
    }
}