package com.smartcollege.dto;

import com.smartcollege.entity.Role;

public class AuthResponse {
    private String token;
    private String refreshToken;
    private Long id;
    private Long userId;
    private String name;
    private String email;
    private Role role;

    public AuthResponse() {}

    public AuthResponse(String token, String refreshToken, Long id, String name, String email, Role role) {
        this.token = token;
        this.refreshToken = refreshToken;
        this.id = id;
        this.userId = id;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getRefreshToken() { return refreshToken; }
    public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}

