package com.example.FennixCommerceJavaAssignment.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class AuthenticationResponse {
    
    private String token;
    private String type = "Bearer";
    private String username;
    private List<String> roles;
    private Long expiresIn;
    
    public AuthenticationResponse(String token, String username, List<String> roles, Long expiresIn) {
        this.token = token;
        this.username = username;
        this.roles = roles;
        this.expiresIn = expiresIn;
    }
}

