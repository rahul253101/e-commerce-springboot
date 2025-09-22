package com.ecommerce.project.security.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class LoginRequest {
    @NotBlank
    String userName;
    @NotBlank
    String userPassword;

    public LoginRequest() {
    }

    public LoginRequest(String userPassword, String userName) {
        this.userPassword = userPassword;
        this.userName = userName;
    }

}
