package com.ecommerce.project.security.response;

import java.util.List;

public class LoginResponse {
    Long userId;
    String userName;
    String jwtToken;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    List<String> roles;

    public LoginResponse() {
    }

    public LoginResponse(Long userId, String userName, String jwtToken, List<String> roles) {
        this.userName = userName;
        this.userId = userId;
        this.jwtToken = jwtToken;
        this.roles = roles;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }


    public String getJwtToken() {
        return jwtToken;
    }


    public void setJwtToken(String jwtToken) {
        this.jwtToken = jwtToken;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }


}
