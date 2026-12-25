package fr.ensim.interop.introrest.web;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
class WebConfig implements WebMvcConfigurer {

	private final ApiTokenInterceptor apiTokenInterceptor;

	WebConfig(ApiTokenInterceptor apiTokenInterceptor) {
		this.apiTokenInterceptor = apiTokenInterceptor;
	}

	/**
	 * Every path is protected, so a new controller is protected without a change here.
	 * The /actuator/health endpoint stays open: Actuator does not use these interceptors.
	 */
	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(apiTokenInterceptor);
	}
}
