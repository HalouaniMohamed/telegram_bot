package fr.ensim.interop.introrest.web;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("api")
record ApiProperties(@NotBlank String token) {
}
