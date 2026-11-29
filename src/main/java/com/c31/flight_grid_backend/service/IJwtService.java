package com.c31.flight_grid_backend.service;

import com.c31.flight_grid_backend.common.TokenType;

import java.util.List;
import java.util.Map;

public interface IJwtService {
    String generateAccessToken(long userId, String username, List<String> authorities);

    String generateRefreshToken(long userId, String username, List<String> authorities);

    String extractUsername(String token, TokenType type);


    String generateTokenConfirmUsername(String username);

    String generateTokenResetPassword(String username);

    boolean isTokenValid(String token, TokenType type);

    String generateToken(TokenType tokenType, Map<String, Object> claims, String username);
}
