package com.shivaxdev.urlshortener;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

// Type-safe config binding — all keys under the "app" prefix in application.properties
@ConfigurationProperties(prefix = "app")
public record ApplicationProperties(
        @DefaultValue("http://localhost:8080")
        String baseUrl,
        @DefaultValue("25")
        int defaultExpiryInDays,
        @DefaultValue("10")
        int pageSize
) {
}
