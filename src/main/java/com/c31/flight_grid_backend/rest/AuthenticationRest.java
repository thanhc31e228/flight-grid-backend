package com.c31.flight_grid_backend.rest;

import com.c31.flight_grid_backend.dto.request.AuthRequest;
import com.c31.flight_grid_backend.dto.request.AuthResetPassword;
import com.c31.flight_grid_backend.dto.response.ResponseData;
import com.c31.flight_grid_backend.dto.response.TokenResponse;
import com.c31.flight_grid_backend.service.IAuthenticationService;
import com.c31.flight_grid_backend.service.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


@RequestMapping("/api/auth")
@RestController
@RequiredArgsConstructor
@Validated
public class AuthenticationRest {
    private final IAuthenticationService authenticationService;
    private final IUserService userService;

    @PostMapping("/access")
    public ResponseData<TokenResponse> login(@Validated @RequestBody AuthRequest authRequest) {
        return new ResponseData<>(HttpStatus.OK.value(), "Login success", authenticationService.getAccessToken(authRequest));
    }

    @PostMapping("/refresh-token")
    public ResponseData<TokenResponse> refreshToken(@RequestHeader("X-Refresh-Token") String refreshToken) {
        return new ResponseData<>(HttpStatus.OK.value(), "Success", authenticationService.getRefreshToken(refreshToken));
    }

    @PostMapping("/reset-password")
    public ResponseData<Void> resetPassword(@Validated @RequestBody AuthResetPassword authResetPassword) {
        userService.resetPassword(authResetPassword);
        return new ResponseData<>(HttpStatus.OK.value(), "Đổi mật khẩu thành công");
    }

}


