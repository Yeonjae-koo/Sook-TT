package com.moviely.moviely.config;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.thymeleaf.spring6.templateresolver.SpringResourceTemplateResolver;

// Thymeleaf 사용 안함.
@Configuration
@EnableConfigurationProperties(ThymeleafConfig.Thymeleaf3Properties.class)
public class ThymeleafConfig {

    @Bean
    public SpringResourceTemplateResolver thymeleafTemplateResolver(
            SpringResourceTemplateResolver defaultTemplateResolver,
            Thymeleaf3Properties thymeleaf3Properties
    ) {
        defaultTemplateResolver.setUseDecoupledLogic(thymeleaf3Properties.isDecoupledLogic());
        return defaultTemplateResolver;
    }

    @Data
    @ConfigurationProperties(prefix = "spring.thymeleaf3")
    public static class Thymeleaf3Properties {
        private boolean decoupledLogic;
    }
}