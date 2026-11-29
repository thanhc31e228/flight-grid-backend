package com.c31.flight_grid_backend.dto.response;

import com.c31.flight_grid_backend.dto.BaseDto;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class UserResponse extends BaseDto implements Serializable {
    private Long id;
    private String fullName;
    private String username;
}
