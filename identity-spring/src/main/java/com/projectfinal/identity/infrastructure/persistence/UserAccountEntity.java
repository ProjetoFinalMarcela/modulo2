package com.projectfinal.identity.infrastructure.persistence;

import com.projectfinal.identity.domain.UserAccount;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "user_account")
@Getter
@Setter
public class UserAccountEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    public static UserAccountEntity fromDomain(UserAccount domain) {
        UserAccountEntity entity = new UserAccountEntity();
        entity.setId(domain.getId());
        entity.setUsername(domain.getUsername());
        entity.setPassword(domain.getPassword());
        return entity;
    }

    public UserAccount toDomain() {
        UserAccount user = new UserAccount();
        user.setId(this.id);
        user.setUsername(this.username);
        user.setPassword(this.password);
        return user;
    }
}
