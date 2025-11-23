package com.projectfinal.identity.application.dto;

import lombok.Data;

@Data
public class SignupResponse {
    private Long id;
    private String username;
    private String message;
}
