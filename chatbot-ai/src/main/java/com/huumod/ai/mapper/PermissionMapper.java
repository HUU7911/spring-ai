package com.huumod.ai.mapper;

import com.huumod.ai.dto.request.PermissionRequest;
import com.huumod.ai.dto.response.PermissionResponse;
import com.huumod.ai.entity.Permission;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PermissionMapper {
    Permission toPermission(PermissionRequest permissionRequest);
    PermissionResponse toPermissionResponse(Permission permission);
}
