package com.projectfinal.identity.domain;

import lombok.Data;

@Data
public class UserAccount {

    private Long id;
    private String username;
    private String password;
}
