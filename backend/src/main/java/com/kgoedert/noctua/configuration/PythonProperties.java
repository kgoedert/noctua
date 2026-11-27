package com.kgoedert.noctua.configuration;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "noctua.python")
public record PythonProperties(String baseUrl, Duration connectTimeout, Duration readTimeout, String authToken) {
}