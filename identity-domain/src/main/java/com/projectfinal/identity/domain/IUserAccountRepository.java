package com.projectfinal.identity.domain;

import java.util.Optional;

public interface IUserAccountRepository {

    UserAccount save(UserAccount user);

    Optional<UserAccount> findByUsername(String username);
}
