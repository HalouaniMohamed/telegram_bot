package fr.ensim.interop.introrest.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("openweather")
public record WeatherProperties(@NotBlank String apiKey, @NotBlank String apiUrl) {
}
