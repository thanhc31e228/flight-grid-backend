package com.c31.flight_grid_backend.service;


import com.c31.flight_grid_backend.dto.request.AuthChangePassword;
import com.c31.flight_grid_backend.dto.request.AuthResetPassword;
import com.c31.flight_grid_backend.dto.request.UserRegister;
import com.c31.flight_grid_backend.dto.response.TokenResponse;
import com.c31.flight_grid_backend.dto.response.UserResponse;
import com.c31.flight_grid_backend.entity.User;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;

public interface IUserService extends UserDetailsService {
    void register(UserRegister userRegister);

    TokenResponse getTokenResponse(User user);

    void resetPassword(AuthResetPassword authResetPassword);

    void updatePassword(AuthChangePassword authChangePassword);
    User getUserByUsername(String username);

    User getUserById(Long id);

    User getByUsername(String username);

    UserResponse getInfo();

    List<User> getAllUser();
    User getCurrentUser();

    Long getCurrentUserId();
}
