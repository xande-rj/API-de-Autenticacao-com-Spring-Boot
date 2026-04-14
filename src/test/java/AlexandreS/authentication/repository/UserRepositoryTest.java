package AlexandreS.authentication.repository;

import static org.junit.jupiter.api.Assertions.*;

import AlexandreS.authentication.entitys.UserEntity;
import AlexandreS.authentication.enums.Roles;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;


import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository repository;

    private UserEntity savedUser;

    @BeforeEach
    void setUp() {
        UserEntity user = new UserEntity();
        user.setName("Alexandre");
        user.setEmail("alexandre@email.com");
        user.setPassword("encodedPassword");
        user.setRole(Roles.USER);

        savedUser = entityManager.persistAndFlush(user);
    }

    // =========================================================
    // existsByEmail
    // =========================================================
    @Nested
    @DisplayName("existsByEmail")
    class ExistsByEmail {

        @Test
        @DisplayName("deve retornar true quando email existe")
        void shouldReturnTrueWhenEmailExists() {
            boolean exists = repository.existsByEmail("alexandre@email.com");

            assertThat(exists).isTrue();
        }

        @Test
        @DisplayName("deve retornar false quando email não existe")
        void shouldReturnFalseWhenEmailDoesNotExist() {
            boolean exists = repository.existsByEmail("naoexiste@email.com");

            assertThat(exists).isFalse();
        }

        @Test
        @DisplayName("deve ser case-sensitive")
        void shouldBeCaseSensitive() {
            boolean exists = repository.existsByEmail("ALEXANDRE@EMAIL.COM");

            assertThat(exists).isFalse();
        }

        @Test
        @DisplayName("deve retornar false para email vazio")
        void shouldReturnFalseForEmptyEmail() {
            boolean exists = repository.existsByEmail("");

            assertThat(exists).isFalse();
        }
    }

    // =========================================================
    // findByEmail
    // =========================================================
    @Nested
    @DisplayName("findByEmail")
    class FindByEmail {

        @Test
        @DisplayName("deve retornar usuário quando email existe")
        void shouldReturnUserWhenEmailExists() {
            Optional<UserEntity> result = repository.findByEmail("alexandre@email.com");

            assertThat(result).isPresent();
            assertThat(result.get().getName()).isEqualTo("Alexandre");
            assertThat(result.get().getEmail()).isEqualTo("alexandre@email.com");
            assertThat(result.get().getRole()).isEqualTo(Roles.USER);
        }

        @Test
        @DisplayName("deve retornar Optional vazio quando email não existe")
        void shouldReturnEmptyWhenEmailNotFound() {
            Optional<UserEntity> result = repository.findByEmail("naoexiste@email.com");

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("deve ser case-sensitive")
        void shouldBeCaseSensitive() {
            Optional<UserEntity> result = repository.findByEmail("ALEXANDRE@EMAIL.COM");

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("deve retornar Optional vazio para email vazio")
        void shouldReturnEmptyForEmptyEmail() {
            Optional<UserEntity> result = repository.findByEmail("");

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("deve retornar o usuário correto quando há múltiplos usuários")
        void shouldReturnCorrectUserWhenMultipleExist() {
            UserEntity outro = new UserEntity();
            outro.setName("Carlos");
            outro.setEmail("carlos@email.com");
            outro.setPassword("outraPassword");
            outro.setRole(Roles.USER);
            entityManager.persistAndFlush(outro);

            Optional<UserEntity> result = repository.findByEmail("carlos@email.com");

            assertThat(result).isPresent();
            assertThat(result.get().getName()).isEqualTo("Carlos");
            assertThat(result.get().getEmail()).isEqualTo("carlos@email.com");
        }
    }
}
