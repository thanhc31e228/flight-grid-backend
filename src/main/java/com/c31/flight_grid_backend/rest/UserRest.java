package com.c31.flight_grid_backend.rest;

import com.c31.flight_grid_backend.dto.request.AuthChangePassword;
import com.c31.flight_grid_backend.dto.request.UserRegister;
import com.c31.flight_grid_backend.dto.response.ResponseData;
import com.c31.flight_grid_backend.dto.response.UserResponse;
import com.c31.flight_grid_backend.service.IUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@Validated
@RequestMapping("/api/v1/user")
@Slf4j(topic = "USER_CONTROLLER")
public class UserRest {
    private final IUserService userService;

    @PostMapping("/register")
    public ResponseData<String> register(@Validated @RequestBody UserRegister userRegister) {
        log.info("register user with username: {}", userRegister.getUsername());
        userService.register(userRegister);
        return new ResponseData<>(HttpStatus.CREATED.value(), "Successful");
    }

    @PostMapping("/change-password")
    public ResponseData<String> changePassword(@Validated @RequestBody AuthChangePassword authChangePassword) {
        userService.updatePassword(authChangePassword);
        return new ResponseData<>(HttpStatus.OK.value(), "Đổi mật khẩu thành công");
    }

    @GetMapping("/info")
    public ResponseData<UserResponse> getUserInfo() {
        return new ResponseData<>(200, "thanh cong", userService.getInfo());
    }
}
