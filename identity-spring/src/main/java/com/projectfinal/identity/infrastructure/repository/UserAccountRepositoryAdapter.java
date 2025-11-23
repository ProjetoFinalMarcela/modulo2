package com.projectfinal.identity.infrastructure.repository;

import com.projectfinal.identity.domain.IUserAccountRepository;
import com.projectfinal.identity.domain.UserAccount;
import com.projectfinal.identity.infrastructure.persistence.UserAccountEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserAccountRepositoryAdapter implements IUserAccountRepository {

    private final UserAccountRepositoryJpa jpaRepository;

    @Override
    public UserAccount save(UserAccount user) {
        UserAccountEntity entity = UserAccountEntity.fromDomain(user);
        UserAccountEntity saved = jpaRepository.save(entity);
        return saved.toDomain();
    }

    @Override
    public Optional<UserAccount> findByUsername(String username) {
        return jpaRepository.findByUsername(username)
                .map(UserAccountEntity::toDomain);
    }
}
