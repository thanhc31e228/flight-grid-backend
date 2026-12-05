package com.c31.flight_grid_backend.service;


import com.c31.flight_grid_backend.dto.request.*;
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

    User getCurrentUser();

    Long getCurrentUserId();
    List<UserResponse> getAllUsers();

    UserResponse createUser(SaveUserRequest request);

    UserResponse updateUser(Long id, SaveUserRequest request);

    UserResponse updateUserStatus(
            Long id,
            UpdateUserStatusRequest request
    );
}
