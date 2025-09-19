package com.fitnestracker.dto;

import java.time.LocalDateTime;

public class UserResponseDto extends BaseDto {
    private String username;
    private String email;
    private String role;

    public UserResponseDto() {}

    public UserResponseDto(Long id, String username, String email, String role, LocalDateTime createdAt, LocalDateTime updatedAt) {
        setId(id);
        this.username = username;
        this.email = email;
        this.role = role;
        setCreatedAt(createdAt);
        setUpdatedAt(updatedAt);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
