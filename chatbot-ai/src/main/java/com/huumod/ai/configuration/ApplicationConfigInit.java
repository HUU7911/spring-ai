package com.huumod.ai.configuration;

import com.huumod.ai.constant.RoleDefine;
import com.huumod.ai.entity.Permission;
import com.huumod.ai.entity.Role;
import com.huumod.ai.entity.User;
import com.huumod.ai.repository.PermissionRepository;
import com.huumod.ai.repository.RoleRepository;
import com.huumod.ai.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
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
        return _ -> {
            if (permissionRepository.count() == 0) {
                createPermissions();
                log.info("created permissions");
            }else if (roleRepository.count() == 0) {
                createRole();
                log.info("created role");
            } else if (userRepository.existsByUsername("admin")) {
                createAdmin();
                log.info("created role has name: {}", RoleDefine.ADMIN.name());
            }
        };
    }

    private void createAdmin() throws IOException {
        File file = new File(FILE_PATH + "user.json");

        User[] users = objectMapper.readValue(file, User[].class);

        List<User> userAdmin = Arrays.stream(users)
                .filter(get -> get.getId() != null)
                .toList();

        userRepository.saveAll(userAdmin);
    }

    private void createPermissions() throws IOException {
        File file = new File(FILE_PATH + "permissions.json");

        Permission[] permissions = objectMapper.readValue(file, Permission[].class);

        List<Permission> permissionList = Arrays.stream(permissions)
                .filter(get -> get.getName() != null)
                .toList();

        permissionRepository.saveAll(permissionList);
    }

    private void createRole() throws IOException {
        File file = new File(FILE_PATH + "/roles.json");

        Role[] roles = objectMapper.readValue(file, Role[].class);

        List<Role> roleList = Arrays.stream(roles)
                .filter(get -> get.getName() != null)
                .toList();

        roleRepository.saveAll(roleList);
    }
}
