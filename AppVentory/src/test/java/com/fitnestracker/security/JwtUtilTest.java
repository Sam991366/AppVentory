package com.fitnestracker.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

	private JwtUtil jwtUtil;
	private UserDetails userDetails;

	@BeforeEach
	void setup() {
		jwtUtil = new JwtUtil();
		// Set test values using reflection or constructor
		try {
			java.lang.reflect.Field secretField = JwtUtil.class.getDeclaredField("secret");
			secretField.setAccessible(true);
			secretField.set(jwtUtil, "mySecretKey123456789012345678901234567890");

			java.lang.reflect.Field expirationField = JwtUtil.class.getDeclaredField("expiration");
			expirationField.setAccessible(true);
			expirationField.set(jwtUtil, 86400000L);

			java.lang.reflect.Field refreshExpirationField = JwtUtil.class.getDeclaredField("refreshExpiration");
			refreshExpirationField.setAccessible(true);
			refreshExpirationField.set(jwtUtil, 604800000L);
		} catch (Exception e) {
			fail("Failed to set test values");
		}

		userDetails = User.withUsername("testuser").password("password").authorities("ROLE_USER").build();
	}

	@Test
	void generateToken_returnsValidToken() {
		String token = jwtUtil.generateToken(userDetails);
		assertNotNull(token);
		assertTrue(jwtUtil.validateToken(token, userDetails));
	}

	@Test
	void extractUsername_fromValidToken_returnsUsername() {
		String token = jwtUtil.generateToken(userDetails);
		String username = jwtUtil.extractUsername(token);
		assertEquals("testuser", username);
	}

	@Test
	void validateToken_withInvalidToken_returnsFalse() {
		assertFalse(jwtUtil.validateToken("invalid.token.here"));
	}

	@Test
	void isRefreshToken_withAccessToken_returnsFalse() {
		String accessToken = jwtUtil.generateToken(userDetails);
		assertFalse(jwtUtil.isRefreshToken(accessToken));
	}
}
