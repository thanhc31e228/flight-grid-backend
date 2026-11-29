package com.c31.flight_grid_backend.service.impl;


import com.c31.flight_grid_backend.common.TokenType;
import com.c31.flight_grid_backend.dto.request.AuthRequest;
import com.c31.flight_grid_backend.dto.response.TokenResponse;
import com.c31.flight_grid_backend.entity.User;
import com.c31.flight_grid_backend.exception.ResourceNotFoundException;
import com.c31.flight_grid_backend.exception.UnauthorizedException;
import com.c31.flight_grid_backend.service.IAuthenticationService;
import com.c31.flight_grid_backend.service.IJwtService;
import com.c31.flight_grid_backend.service.IUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "AUTHENTICATION-SERVICE")
public class AuthenticationServiceImpl implements IAuthenticationService {
    private final IJwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final IUserService userService;

    @Override
    public TokenResponse getAccessToken(AuthRequest authRequest) {
        log.info("Get access token");
        List<String> authorities = new ArrayList<>();
        try {
            // neu khong co exception thi login thanh cong
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword()));
            log.info("isAuthenticated: {}", authentication.isAuthenticated());
            log.info("Authorities: {}", authentication.getAuthorities().toString());
            // lay ra authorities
            authentication.getAuthorities().forEach(authority -> authorities.add(authority.getAuthority()));
        } catch (AuthenticationException e) {
            log.error("Login fail, message: {}", e.getMessage());
            throw new UnauthorizedException(e.getMessage());
        }
        var user = userService.getUserByUsername(authRequest.getUsername());
        return userService.getTokenResponse(user);
    }

    @Override
    public TokenResponse getRefreshToken(String token) {
        log.info("Get refresh token");
        String username = jwtService.extractUsername(token, TokenType.REFRESH_TOKEN);
        var user = userService.getUserByUsername(username);
        List<String> authorities = new ArrayList<>();
        user.getAuthorities().forEach(authority -> authorities.add(authority.getAuthority()));
        String accessToken = jwtService.generateAccessToken(user.getId(), username, authorities);
        String refreshToken = jwtService.generateRefreshToken(user.getId(), username, authorities);
        return TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Override
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResourceNotFoundException("User not authenticated");
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof User user) {
            return user; //  Trả về entity User nếu principal là User
        } else if (principal instanceof UserDetails userDetails) {
            //  Nếu không phải User, lấy email rồi tìm trong DB
            log.info("Principal is UserDetails");
            return userService.getUserByUsername(userDetails.getUsername());
        }
        log.error("Principal is not User or UserDetails");
        throw new ResourceNotFoundException("User not found");
    }

}
