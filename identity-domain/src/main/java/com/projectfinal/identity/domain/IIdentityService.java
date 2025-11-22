package com.projectfinal.identity.domain;

public interface IIdentityService {

    UserAccount signup(String username, String rawPassword);

    String login(String username, String rawPassword);
}
