package com.c31.flight_grid_backend.mapper;

import com.c31.flight_grid_backend.dto.request.UserRegister;
import com.c31.flight_grid_backend.dto.response.UserResponse;
import com.c31.flight_grid_backend.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


import static org.mapstruct.NullValuePropertyMappingStrategy.IGNORE;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = IGNORE)
public interface UserMapper {
    User registerToUser(UserRegister userRegister);

    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "roles", ignore = true)
    UserResponse toUserResponse(User user);
}
