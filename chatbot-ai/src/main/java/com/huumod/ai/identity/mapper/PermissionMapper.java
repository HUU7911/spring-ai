package com.huumod.ai.identity.mapper;

import com.huumod.ai.identity.dto.request.PermissionRequest;
import com.huumod.ai.identity.dto.response.PermissionResponse;
import com.huumod.ai.identity.entity.Permission;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PermissionMapper {
    Permission toPermission(PermissionRequest permissionRequest);
    PermissionResponse toPermissionResponse(Permission permission);
}
