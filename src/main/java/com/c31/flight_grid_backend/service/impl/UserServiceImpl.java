package com.c31.flight_grid_backend.service.impl;

import com.c31.flight_grid_backend.common.TokenType;
import com.c31.flight_grid_backend.dto.request.AuthChangePassword;
import com.c31.flight_grid_backend.dto.request.AuthResetPassword;
import com.c31.flight_grid_backend.dto.request.UserRegister;
import com.c31.flight_grid_backend.dto.response.TokenResponse;
import com.c31.flight_grid_backend.dto.response.UserResponse;
import com.c31.flight_grid_backend.entity.Role;
import com.c31.flight_grid_backend.entity.User;
import com.c31.flight_grid_backend.entity.UserStatus;
import com.c31.flight_grid_backend.exception.*;
import com.c31.flight_grid_backend.mapper.UserMapper;
import com.c31.flight_grid_backend.repository.UserRepo;
import com.c31.flight_grid_backend.service.IJwtService;
import com.c31.flight_grid_backend.service.IRoleService;
import com.c31.flight_grid_backend.service.IUserHasRoleService;
import com.c31.flight_grid_backend.service.IUserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Slf4j(topic = "USER_SERVICE")
@Transactional
public class UserServiceImpl implements IUserService {
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final IJwtService jwtService;
    private final IRoleService roleService;
    private final IUserHasRoleService userHasRoleService;
    @Override
    public void register(UserRegister userRegister) {
        validationUserRegister(userRegister);
        User user = userMapper.registerToUser(userRegister);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setFullName(userRegister.getUsername());
        user = userRepo.save(user);
        user.setStatus(UserStatus.ACTIVE);
        Role role = roleService.findRoleByName("user");
        // user tao moi se co role la user
        userHasRoleService.saveUserHasRole(user, role);
    }

    private void validationUserRegister(UserRegister userRegister) {
        if (!isMatchPassword(userRegister.getPassword(), userRegister.getConfirmPassword())) {
            throw new PasswordMismatchException("Mật khẩu không khớp");
        }
        if (userRepo.existsByUsername(userRegister.getUsername())) {
            throw new ConflictResourceException("Username đã được sử dụng");
        }
    }
    private boolean isMatchPassword(String password, String confirmPassword) {
        return password.equals(confirmPassword);
    }
    @Override
    public TokenResponse getTokenResponse(User user) {
        return TokenResponse.builder()
                .accessToken(jwtService.generateAccessToken(user.getId(), user.getUsername(), user.getAuthorities().stream().map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toList())))
                .refreshToken(jwtService.generateRefreshToken(user.getId(), user.getUsername(), user.getAuthorities().stream().map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toList())))
                .username(user.getUsername())
                .fullName(user.getFullName())
                .build();
    }

    @Override
    public void resetPassword(AuthResetPassword authResetPassword) {
        String token = authResetPassword.getToken();
        User user = validateTokenForResetPassword(token);
        String passwordNew = authResetPassword.getNewPassword();
        if (!isMatchPassword(passwordNew, authResetPassword.getConfirmPassword())) {
            throw new PasswordMismatchException("Mật khẩu không khớp");
        }
        user.setPassword(passwordEncoder.encode(passwordNew));
        userRepo.save(user);
    }

    @Override
    public void updatePassword(AuthChangePassword authChangePassword) {
        log.info("update password");
        User currentUser = validateTokenForUpdatePassword(authChangePassword.getToken());
        validateUpdatePassword(authChangePassword, currentUser);
        currentUser.setPassword(passwordEncoder.encode(authChangePassword.getNewPassword()));
        userRepo.save(currentUser);
    }

    @Override
    public User getUserByUsername(String username) {
        return userRepo.findByUsername(username).orElseThrow(() -> {
            log.warn("User not found by email: {}", username);
            return new ResourceNotFoundException("Không tìm thấy user {}" + username);
        });
    }

    @Override
    public User getUserById(Long id) {
        return userRepo.findById(id).orElseThrow(() -> {
            log.warn("User not found by id: {}", id);
            return new ResourceNotFoundException("Không tìm thấy user {}" + id);
        });
    }

    @Override
    public User getByUsername(String username) {
        return userRepo.findByUsername(username).orElseThrow(() -> {
            log.warn("User not found by username: {}", username);
            return new ResourceNotFoundException("Không tìm thấy user {}" + username);
        });
    }

    @Override
    public UserResponse getInfo() {
        return userMapper.toUserResponse(getCurrentUser());
    }

    @Override
    public List<User> getAllUser() {
        return userRepo.findAll();
    }

    @Override
    public User getCurrentUser() {

        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            throw new UnauthorizedException(
                    "Bạn chưa đăng nhập"
            );
        }

        String username = authentication.getName();

        return userRepo.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Không tìm thấy người dùng"
                ));
    }

    @Override
    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepo.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private User validateTokenForResetPassword(String token) {
        // validate token
        var username = jwtService.extractUsername(token, TokenType.RESET_PASSWORD_TOKEN);

        // validate user is active or not
        var user = userRepo.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not found!"));
        if (!user.isEnabled()) {
            throw new InvalidDataException("User not active");
        }
        return user;
    }
    private void validateUpdatePassword(AuthChangePassword authChangePassword, User currentUser) {
        String currentPassword = authChangePassword.getCurrentPassword();
        String newPassword = authChangePassword.getNewPassword();
        if (!passwordEncoder.matches(currentPassword, currentUser.getPassword())) {
            throw new PasswordMismatchException("Mật khẩu hiện tại không đúng");
        }
        if (!isMatchPassword(newPassword, authChangePassword.getConfirmPassword())) {
            throw new PasswordMismatchException("Nhập lại mật khẩu không khớp");
        }
        if (passwordEncoder.matches(newPassword, currentUser.getPassword())) {
            throw new PasswordMismatchException("Mật khẩu mới không được trùng với mật khẩu cũ");
        }
    }

    private void validateUserActivationStatus(User user) {
        if (user.getStatus() == UserStatus.ACTIVE) {
            throw new ConflictResourceException("Tài khoản đã được kích hoạt trước đó!");
        }
    }

    private void validateToken(String token, TokenType type) {
        if (!jwtService.isTokenValid(token, type)) {
            throw new InvalidTokenException("Token không hợp lệ");
        }
    }

    private void activateUserAccount(User user) {
        user.setStatus(UserStatus.ACTIVE);
        userRepo.save(user);
    }


    private User findUserByIdOrThrow(Long id) {
        return userRepo.findById(id).orElseThrow(() -> {
            log.error("User not found, id: {}", id);
            return new ResourceNotFoundException("User not found");
        });
    }

    private User validateTokenForUpdatePassword(String token) {
        // validate token
        var email = jwtService.extractUsername(token, TokenType.ACCESS_TOKEN);

        // validate user is active or not
        var user = userRepo.findByUsername(email).orElseThrow(() -> new ResourceNotFoundException("User not found!"));
        if (!user.isEnabled()) {
            throw new InvalidDataException("User not active");
        }
        return user;
    }

}
