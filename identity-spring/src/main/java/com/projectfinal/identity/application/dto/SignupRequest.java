package com.projectfinal.identity.application.dto;

import lombok.Data;

@Data
public class SignupRequest {
    private String username;
    private String password;
}
