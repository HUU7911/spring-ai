package com.huumod.ai.identity.mapper;

import com.huumod.ai.identity.dto.request.UserCreationRequest;
import com.huumod.ai.identity.dto.request.UserUpdateRequest;
import com.huumod.ai.identity.dto.response.UserResponse;
import com.huumod.ai.identity.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "roles", ignore = true)
    User toUser(UserCreationRequest request);

    UserResponse toUserResponse(User user);

    @Mapping(target = "roles", ignore = true)
    void updateUser(@MappingTarget User user, UserUpdateRequest request);
}
