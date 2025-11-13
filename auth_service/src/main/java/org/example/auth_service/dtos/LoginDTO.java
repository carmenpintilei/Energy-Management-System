package org.example.auth_service.dtos;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class LoginDTO {
    private String username;
    private String password;
}
