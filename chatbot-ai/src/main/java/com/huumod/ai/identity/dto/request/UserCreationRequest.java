package com.huumod.ai.identity.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserCreationRequest {

    String id;

    String username;
    String password;
    String firstName;
    String lastName;
    String email;
    LocalDate birthDate;
    Set<String> roles;
}
