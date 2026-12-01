package com.fitness.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.cors")
public class CorsProperties {
    private String allowedOrigins = "http://localhost:5500,http://127.0.0.1:5500";
}
