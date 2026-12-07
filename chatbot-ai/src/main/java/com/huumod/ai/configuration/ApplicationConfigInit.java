package com.huumod.ai.configuration;

import com.huumod.ai.constant.RoleDefine;
import com.huumod.ai.entity.Role;
import com.huumod.ai.entity.User;
import com.huumod.ai.repository.RoleRepository;
import com.huumod.ai.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.HashSet;

@Slf4j
@RequiredArgsConstructor
@Configuration
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ApplicationConfigInit {

    PasswordEncoder passwordEncoder;

    @NonFinal
    final String ADMIN_USERNAME = "admin";

    @NonFinal
    final String ADMIN_PASSWORD = "12345678";

    @Bean
    ApplicationRunner initApplicationRunner(UserRepository userRepository, RoleRepository roleRepository) {
        return _ -> {
            if (userRepository.findByUsername("admin").isEmpty()) {

                roleRepository.save(Role.builder()
                        .name(RoleDefine.USER.name())
                        .description("has role user")
                        .build()
                );

                Role adminRole = roleRepository.save(
                        Role.builder()
                                .name(RoleDefine.ADMIN.name())
                                .description("has role admin")
                                .build()
                );

                var roles = new HashSet<Role>();
                roles.add(adminRole);

                User user = User.builder()
                        .username(ADMIN_USERNAME)
                        .password(passwordEncoder.encode(ADMIN_PASSWORD))
                        .roles(roles)
                        .firstName("tran")
                        .lastName("huu")
                        .email("trihuutran4@gmail.com")
                        .birthDate(LocalDate.of(2006, 4, 5))
                        .build();
                userRepository.save(user);
                log.info("admin user has created with admin username: {}", ADMIN_USERNAME);
            }
            log.info("Application has been initialized...");
        };
    }
}
