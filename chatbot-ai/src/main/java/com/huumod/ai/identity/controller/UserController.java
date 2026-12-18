package com.huumod.ai.identity.controller;

import com.huumod.ai.common.ApiResponse;
import com.huumod.ai.identity.dto.request.UserCreationRequest;
import com.huumod.ai.identity.dto.request.UserUpdateRequest;
import com.huumod.ai.identity.dto.response.UserResponse;
import com.huumod.ai.identity.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserController {

    UserService userService;

    @PostMapping("/create")
    ApiResponse<UserResponse> createUser(@RequestBody UserCreationRequest request) {
        return ApiResponse.<UserResponse>builder()
                .results(userService.createUser(request))
                .build();
    }

    @GetMapping("/{Id}")
    ApiResponse<UserResponse> getUser(@PathVariable String Id) {
        return ApiResponse.<UserResponse>builder()
                .results(userService.getUserById(Id))
                .build();
    }

    @GetMapping
    ApiResponse<List<UserResponse>> getAllUsers() {
        return ApiResponse.<List<UserResponse>>builder()
                .results(userService.getAllUsers())
                .build();
    }

    @DeleteMapping("/delete/{Id}")
    ApiResponse<Void> deleteUser(@PathVariable String Id) {
        userService.deleteUserById(Id);

        return ApiResponse.<Void>builder()
                .message("User deleted successfully")
                .build();
    }

    @GetMapping("/myInfor")
    ApiResponse<UserResponse> getMyInFor() {
        return ApiResponse.<UserResponse>builder()
                .results(userService.getMyInfor())
                .build();
    }

    @PutMapping("/update")
    ApiResponse<UserResponse> updateUser(@RequestBody UserUpdateRequest request) {
        return ApiResponse.<UserResponse>builder()
                .results(userService.updateUser(request))
                .build();
    }
}
