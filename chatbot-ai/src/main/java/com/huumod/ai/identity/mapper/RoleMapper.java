package com.huumod.ai.identity.mapper;

import com.huumod.ai.identity.dto.request.RoleRequest;
import com.huumod.ai.identity.dto.response.RoleResponse;
import com.huumod.ai.identity.entity.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RoleMapper {

    @Mapping(target = "permissions", ignore = true)
    Role toRole(RoleRequest roleRequest);

    @Mapping(target = "name")
    RoleResponse toRoleResponse(Role role);
}

