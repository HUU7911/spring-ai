package com.huumod.ai.mapper;

import com.huumod.ai.dto.request.RoleRequest;
import com.huumod.ai.dto.response.RoleResponse;
import com.huumod.ai.entity.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RoleMapper {

    @Mapping(target = "permissions", ignore = true)
    Role toRole(RoleRequest roleRequest);

    @Mapping(target = "name")
    RoleResponse toRoleResponse(Role role);
}

