package fr.ensim.interop.introrest.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Refuses each REST call that does not have the header "Authorization: Bearer (API_TOKEN)". */
@Component
class ApiTokenInterceptor implements HandlerInterceptor {

	private final byte[] expected;

	ApiTokenInterceptor(ApiProperties properties) {
		this.expected = ("Bearer " + properties.token()).getBytes(StandardCharsets.UTF_8);
	}

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
		String header = request.getHeader(HttpHeaders.AUTHORIZATION);
		// MessageDigest.isEqual takes the same time wherever the first difference is,
		// so the answer time does not help an attacker to guess the token.
		if (header != null && MessageDigest.isEqual(expected, header.getBytes(StandardCharsets.UTF_8))) {
			return true;
		}
		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
		return false;
	}
}
