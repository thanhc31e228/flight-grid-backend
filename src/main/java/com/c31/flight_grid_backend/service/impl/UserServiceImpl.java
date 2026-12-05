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
import com.c31.flight_grid_backend.dto.request.SaveUserRequest;
import com.c31.flight_grid_backend.dto.request.UpdateUserStatusRequest;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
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
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void register(UserRegister userRegister) {
        validationUserRegister(userRegister);

        User user = userMapper.registerToUser(userRegister);

        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        user.setStatus(UserStatus.ACTIVE);

        user = userRepo.save(user);

        Role role = roleService.findRoleByName("user");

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
    public List<UserResponse> getAllUsers() {
        requireAdmin();

        return userRepo
                .findAll(Sort.by("id").ascending())
                .stream()
                .map(UserResponse::from)
                .toList();
    }
    @Override
    public UserResponse createUser(SaveUserRequest request) {
        requireAdmin();

        String username = validateUsername(request.username());

        validatePassword(request.password());

        if (userRepo.existsByUsername(username)) {
            throw new ConflictResourceException(
                    "Username đã được sử dụng"
            );
        }

        Role role = getRequestedRole(request.roles());

        User user = new User();

        user.setUsername(username);

        user.setPassword(
                passwordEncoder.encode(request.password())
        );

        user.setStatus(UserStatus.ACTIVE);

        user = userRepo.save(user);

        assignRole(user, role);

        return UserResponse.from(user);
    }
    @Override
    public UserResponse updateUser(
            Long id,
            SaveUserRequest request
    ) {
        User currentUser = requireAdmin();

        User user = getUserById(id);

        checkNotSelf(currentUser, user);

        String username = validateUsername(request.username());

        // Không cho thay đổi tên đăng nhập
        if (!user.getUsername().equals(username)) {
            throw new InvalidDataException(
                    "Không được thay đổi tên đăng nhập"
            );
        }

        Role role = getRequestedRole(request.roles());

        // Chỉ cập nhật mật khẩu nếu có nhập mật khẩu mới
        if (request.password() != null
                && !request.password().isEmpty()) {

            validatePassword(request.password());

            user.setPassword(
                    passwordEncoder.encode(request.password())
            );
        }

        // Cập nhật quyền
        assignRole(user, role);

        userRepo.save(user);

        return UserResponse.from(user);
    }
    @Override
    public UserResponse updateUserStatus(
            Long id,
            UpdateUserStatusRequest request
    ) {
        User currentUser = requireAdmin();

        User user = getUserById(id);

        checkNotSelf(currentUser, user);

        if (request.status() != UserStatus.ACTIVE
                && request.status() != UserStatus.INACTIVE) {

            throw new InvalidDataException(
                    "Trạng thái tài khoản không hợp lệ"
            );
        }

        user.setStatus(request.status());

        userRepo.save(user);

        return UserResponse.from(user);
    }
    private User requireAdmin() {
        User currentUser = getCurrentUser();

        if (!currentUser.isEnabled()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Tài khoản đã bị khóa"
            );
        }

        boolean isAdmin = currentUser.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        "admin".equals(authority.getAuthority())
                );

        if (!isAdmin) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Bạn không có quyền quản lý tài khoản"
            );
        }

        return currentUser;
    }
    private void checkNotSelf(
            User currentUser,
            User targetUser
    ) {
        if (currentUser.getId().equals(targetUser.getId())) {
            throw new InvalidDataException(
                    "Không thể thực hiện thao tác với tài khoản hiện tại"
            );
        }
    }
    private String validateUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new InvalidDataException(
                    "Tên đăng nhập không được để trống"
            );
        }

        String value = username.trim();

        if (value.length() > 255) {
            throw new InvalidDataException(
                    "Tên đăng nhập quá dài"
            );
        }

        return value;
    }
    private void validatePassword(String password) {
        if (password == null || password.isBlank()) {
            throw new InvalidDataException(
                    "Mật khẩu không được để trống"
            );
        }

//        if (password.length() < 8) {
//            throw new InvalidDataException(
//                    "Mật khẩu phải có ít nhất 8 ký tự"
//            );
//        }
    }
    private Role getRequestedRole(List<String> roles) {
        if (roles == null || roles.size() != 1) {
            throw new InvalidDataException(
                    "Tài khoản phải có một quyền"
            );
        }

        String roleName = roles.get(0);

        if (!"user".equals(roleName)
                && !"admin".equals(roleName)) {

            throw new InvalidDataException(
                    "Quyền tài khoản không hợp lệ"
            );
        }

        return roleService.findRoleByName(roleName);
    }
    private void assignRole(User user, Role role) {

        String roleName = role.getName();

        // Xóa các quyền cũ khác với quyền mới
        user.getRoles().removeIf(userHasRole ->
                !roleName.equals(
                        userHasRole.getRole().getName()
                )
        );

        // Kiểm tra đã có quyền này chưa
        boolean exists = user.getRoles()
                .stream()
                .anyMatch(userHasRole ->
                        roleName.equals(
                                userHasRole.getRole().getName()
                        )
                );

        // Đồng bộ việc xóa quyền cũ xuống database
        userRepo.flush();

        // Thêm quyền mới nếu chưa tồn tại
        if (!exists) {
            userHasRoleService.saveUserHasRole(user, role);
        }

        userRepo.flush();

        // Tải lại danh sách quyền từ database
        entityManager.refresh(user);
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
