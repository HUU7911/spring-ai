package com.huumod.ai.identity.service;

import com.huumod.ai.constant.RoleDefine;
import com.huumod.ai.identity.dto.request.UserCreationRequest;
import com.huumod.ai.identity.dto.request.UserUpdateRequest;
import com.huumod.ai.identity.dto.response.UserResponse;
import com.huumod.ai.identity.entity.Role;
import com.huumod.ai.identity.entity.User;
import com.huumod.ai.exception.AppException;
import com.huumod.ai.exception.ErrorCode;
import com.huumod.ai.identity.mapper.UserMapper;
import com.huumod.ai.identity.repository.RoleRepository;
import com.huumod.ai.identity.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserService {

    UserMapper userMapper;
    UserRepository userRepository;
    PasswordEncoder passwordEncoder;
    RoleRepository roleRepository;

    @Transactional
    public UserResponse createUser(UserCreationRequest request){
        if (userRepository.existsByEmail(request.getEmail()))
            throw new AppException(ErrorCode.USER_NOT_EXISTS);

        User user = userMapper.toUser(request);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        HashSet<Role> roles = new HashSet<>();
        roleRepository.findById(RoleDefine.USER.name()).ifPresent(roles::add);

        user.setRoles(roles);

        try {
            user =  userRepository.save(user);
        }catch (AppException e){
            throw new AppException(ErrorCode.USER_NOT_EXISTS);
        }

        return userMapper.toUserResponse(user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse getUserById(String id){
        User user = userRepository.findById(id).orElseThrow(
                () -> new RuntimeException("User with id " + id + " not found")
        );

        return userMapper.toUserResponse(user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getAllUsers(){
        return userRepository.findAll()
                .stream()
                .map(userMapper::toUserResponse)
                .toList();
    }

    public UserResponse updateUser(UserUpdateRequest request){
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();

        var user = userRepository.findById(userId).orElseThrow(
                () -> new AppException(ErrorCode.USER_NOT_FOUND)
        );

        userMapper.updateUser(user, request);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userMapper.toUserResponse(user);
    }

    public void deleteUserById(String id){
        userRepository.deleteById(id);
    }

    public UserResponse getMyInfor() {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();

        return userMapper.toUserResponse(userRepository.findById(userId).orElseThrow(
                () -> new AppException(ErrorCode.USER_NOT_EXISTS)
        ));
    }
}
