package com.fitnestracker.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.fitnestracker.dto.LoginRequestDto;
import com.fitnestracker.dto.LoginResponseDto;
import com.fitnestracker.model.User;
import com.fitnestracker.repository.UserRepository;
import com.fitnestracker.security.JwtUtil;

@Service
public class AuthService {

	private final AuthenticationManager authenticationManager;
	private final JwtUtil jwtUtil;
	private final UserRepository userRepository;

	@Value("${jwt.expiration}")
	private Long expiration;

	public AuthService(AuthenticationManager authenticationManager, JwtUtil jwtUtil, UserRepository userRepository) {
		this.authenticationManager = authenticationManager;

		this.jwtUtil = jwtUtil;
		this.userRepository = userRepository;
	}

	public LoginResponseDto login(LoginRequestDto loginRequest) {
		try {
			Authentication authentication = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

			UserDetails userDetails = (UserDetails) authentication.getPrincipal();
			String accessToken = jwtUtil.generateToken(userDetails);

			User user = userRepository.findByUsername(loginRequest.getUsername())
					.orElseThrow(() -> new RuntimeException("User not found"));

			return new LoginResponseDto(accessToken, expiration, user.getUsername(), user.getRole());
		} catch (Exception e) {
			throw new BadCredentialsException("Invalid username or password");
		}
	}

}
