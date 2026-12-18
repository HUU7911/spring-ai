package com.huumod.ai.configuration;

import com.huumod.ai.constant.RoleDefine;
import com.huumod.ai.identity.entity.Permission;
import com.huumod.ai.identity.entity.Role;
import com.huumod.ai.identity.entity.User;
import com.huumod.ai.identity.repository.PermissionRepository;
import com.huumod.ai.identity.repository.RoleRepository;
import com.huumod.ai.identity.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ApplicationConfigInit {

    @NonFinal
    private static final String FILE_PATH = "data-source/user/";

    UserRepository userRepository;
    RoleRepository roleRepository;
    PermissionRepository permissionRepository;
    ObjectMapper objectMapper;

    @Bean
    public ApplicationRunner applicationRunner() {
        return args -> {
            if (permissionRepository.count() == 0) {
                createPermissions();
                log.info("Created permissions");
            }

            if (roleRepository.count() == 0) {
                createRole();
                log.info("Created roles");
            }

            if (!userRepository.existsByUsername("admin")) {
                createAdmin();
                log.info("Created admin account");
            }
        };
    }

    private void createAdmin() throws IOException {
        User[] users = objectMapper
                .readValue(new ClassPathResource("data-source/user/user.json").getInputStream(), User[].class);

        List<User> userAdmin = Arrays.stream(users)
                .filter(user -> user.getId() != null)
                .toList();

        userRepository.saveAll(userAdmin);
    }

    private void createPermissions() throws IOException {
        Permission[] permissions = objectMapper
                .readValue(new ClassPathResource("data-source/user/permissions.json").getInputStream(), Permission[].class);

        List<Permission> permissionList = Arrays.stream(permissions)
                .filter(permission -> permission.getName() != null)
                .toList();

        permissionRepository.saveAll(permissionList);
    }

    private void createRole() throws IOException {
        Role[] roles = objectMapper
                .readValue(new ClassPathResource("data-source/user/roles.json").getInputStream(), Role[].class);

        List<Role> roleList = Arrays.stream(roles)
                .filter(role -> role.getName() != null)
                .toList();

        roleRepository.saveAll(roleList);
    }
}
