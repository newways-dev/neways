package com.kate.neways.account;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@Transactional
class AccountMappingTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    EntityManager entityManager;

    @Autowired
    AppUserRepository userRepository;

    @Test
    void savesUserWithRolesAndFindsItByEmail() {
        Role user = entityManager.find(Role.class, "USER");
        Role admin = entityManager.find(Role.class, "ADMIN");
        AppUser lena = new AppUser("Lena@Mail.de", "{bcrypt}hash");
        lena.addRole(user);
        lena.addRole(admin);
        entityManager.persist(lena);
        entityManager.flush();
        entityManager.clear();

        AppUser found = userRepository.findByEmail("lena@mail.de").orElseThrow();

        assertThat(found.getEmail()).isEqualTo("lena@mail.de");
        assertThat(found.getRoles()).extracting(Role::getCode).containsExactlyInAnyOrder("USER", "ADMIN");
        assertThat(found.getCreatedAt()).isNotNull();
    }
}
