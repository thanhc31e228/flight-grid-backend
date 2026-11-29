package com.c31.flight_grid_backend.service;

import com.c31.flight_grid_backend.dto.request.AuthRequest;
import com.c31.flight_grid_backend.dto.response.TokenResponse;
import com.c31.flight_grid_backend.entity.User;

public interface IAuthenticationService {
    TokenResponse getAccessToken(AuthRequest authRequest);

    TokenResponse getRefreshToken(String token);

    User getCurrentUser();
}
