package AlexandreS.authentication.service;

import AlexandreS.authentication.dto.*;
import AlexandreS.authentication.entitys.UserEntity;
import AlexandreS.authentication.enums.Roles;
import AlexandreS.authentication.exception.ApplicationException;
import AlexandreS.authentication.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repository;

    @Mock
    private PasswordEncoder encoder;

    @Mock
    private JwtService jwt;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private UserService userService;

    private UserEntity userEntity;

    @BeforeEach
    void setUp() {
        userEntity = new UserEntity();
        userEntity.setId(1L);
        userEntity.setName("Alexandre");
        userEntity.setEmail("alexandre@email.com");
        userEntity.setPassword("encodedPassword");
        userEntity.setRole(Roles.USER);
    }

    // =========================================================
    // registerUser
    // =========================================================
    @Nested
    @DisplayName("registerUser")
    class RegisterUser {

        @Test
        @DisplayName("deve registrar usuário com sucesso e retornar token")
        void shouldRegisterUserSuccessfully() throws Exception {
            UserRequestDTO request = new UserRequestDTO("Alexandre", "alexandre@email.com", "senha123");

            when(repository.existsByEmail("alexandre@email.com")).thenReturn(false);
            when(encoder.encode("senha123")).thenReturn("encodedPassword");
            when(repository.save(any(UserEntity.class))).thenReturn(userEntity);
            when(jwt.generationToken(1L)).thenReturn("jwt-token");

            UserResponseDTO response = userService.registerUser(request);

            assertThat(response).isNotNull();
            assertThat(response.token()).isEqualTo("jwt-token");
            verify(repository).save(any(UserEntity.class));
        }

        @Test
        @DisplayName("deve lançar exceção quando email já existe")
        void shouldThrowWhenEmailAlreadyExists() {
            UserRequestDTO request = new UserRequestDTO("Alexandre", "alexandre@email.com", "senha123");

            when(repository.existsByEmail("alexandre@email.com")).thenReturn(true);

            assertThatThrownBy(() -> userService.registerUser(request))
                    .isInstanceOf(ApplicationException.class)
                    .hasMessageContaining("Email already exists");

            verify(repository, never()).save(any());
        }
    }

    // =========================================================
    // loginUser
    // =========================================================
    @Nested
    @DisplayName("loginUser")
    class LoginUser {

        @Test
        @DisplayName("deve fazer login com sucesso e retornar token")
        void shouldLoginSuccessfully() throws Exception {
            LoginRequestDTO login = new LoginRequestDTO("alexandre@email.com", "senha123");

            when(repository.existsByEmail("alexandre@email.com")).thenReturn(true);
            when(repository.findByEmail("alexandre@email.com")).thenReturn(Optional.of(userEntity));
            when(encoder.matches("senha123", "encodedPassword")).thenReturn(true);
            when(jwt.generationToken(1L)).thenReturn("jwt-token");

            LoginResponseDTO response = userService.loginUser(login);

            assertThat(response).isNotNull();
            assertThat(response.token()).isEqualTo("jwt-token");
        }

        @Test
        @DisplayName("deve lançar exceção quando email não existe")
        void shouldThrowWhenEmailNotFound() {
            LoginRequestDTO login = new LoginRequestDTO("naoexiste@email.com", "senha123");

            when(repository.existsByEmail("naoexiste@email.com")).thenReturn(false);

            assertThatThrownBy(() -> userService.loginUser(login))
                    .isInstanceOf(ApplicationException.class)
                    .hasMessageContaining("Email does not exist");
        }

        @Test
        @DisplayName("deve lançar exceção quando senha está incorreta")
        void shouldThrowWhenPasswordIsWrong() {
            LoginRequestDTO login = new LoginRequestDTO("alexandre@email.com", "senhaErrada");

            when(repository.existsByEmail("alexandre@email.com")).thenReturn(true);
            when(repository.findByEmail("alexandre@email.com")).thenReturn(Optional.of(userEntity));
            when(encoder.matches("senhaErrada", "encodedPassword")).thenReturn(false);

            assertThatThrownBy(() -> userService.loginUser(login))
                    .isInstanceOf(ApplicationException.class)
                    .hasMessageContaining("Incorrect password");
        }
    }

    // =========================================================
    // getAllUsers
    // =========================================================
    @Nested
    @DisplayName("getAllUsers")
    class GetAllUsers {

        @Test
        @DisplayName("deve retornar lista de usuários com sucesso Role User")
        void shouldReturnAllUsersUser() {
            Pageable pageable = PageRequest.of(0, 1);
            Page<UserEntity> fakePage = new PageImpl<>(List.of(userEntity), pageable,1L);

            when(authentication.getName()).thenReturn("1");
            when(repository.existsById(1L)).thenReturn(true);
            when(repository.findById(1L)).thenReturn(Optional.of(userEntity));
            when(repository.findAll(pageable)).thenReturn(fakePage);

            Page<UsersResponseDTO> result = userService.getAllUsers(authentication, pageable);
            assertThat(result.getTotalElements()).isEqualTo(1L);
            assertThat(result.getContent().getFirst().email()).isEqualTo(null);


            assertThat(result.getTotalPages()).isEqualTo(1);
            assertThat(result.getNumber()).isEqualTo(0);
        }
        @Test
        @DisplayName("deve retornar lista de usuários com sucesso Role Admin")
        void shouldReturnAllUsersAdmin() {
            UserEntity userAdmin = new UserEntity();
            userAdmin.setId(2L);
            userAdmin.setRole(Roles.ADMIN);

            Pageable pageable = PageRequest.of(0, 1);
            Page<UserEntity> fakePage = new PageImpl<>(List.of(userEntity), pageable,1L);

            when(authentication.getName()).thenReturn("2");
            when(repository.existsById(2L)).thenReturn(true);
            when(repository.findById(2L)).thenReturn(Optional.of(userAdmin));
            when(repository.findAll(pageable)).thenReturn(fakePage);

            Page<UsersResponseDTO> result = userService.getAllUsers(authentication, pageable);

            assertThat(result.getTotalElements()).isEqualTo(1L);
            assertThat(result.getTotalPages()).isEqualTo(1);
            assertThat(result.getContent().getFirst().email()).isEqualTo(userEntity.getEmail());
            assertThat(result.getNumber()).isEqualTo(0);
        }

        @Test
        @DisplayName("deve lançar exceção quando autenticação não encontra usuário")
        void shouldThrowWhenAuthenticationFails() {
            Pageable pageable = PageRequest.of(1, 6);
            when(authentication.getName()).thenReturn("99");

            assertThatThrownBy(() -> userService.getAllUsers(authentication, pageable))
                    .isInstanceOf(ApplicationException.class)
                    .hasMessageContaining("User Authentication not work");
        }


        // =========================================================
        // getUser
        // =========================================================
        @Nested
        @DisplayName("getUser")
        class GetUser {

            @Test
            @DisplayName("deve retornar usuário por ID com sucesso")
            void shouldReturnUserById() {

                when(repository.existsById(anyLong())).thenReturn(true);


                when(repository.findById(1L)).thenReturn(Optional.of(userEntity));

                UsersResponseDTO result = userService.getUser(1L, authentication);

                assertThat(result.name()).isEqualTo("Alexandre");
                assertThat(result.email()).isEqualTo("alexandre@email.com");
                assertThat(result.role()).isEqualTo(Roles.USER);
            }

            @Test
            @DisplayName("deve lançar exceção quando usuário e autenticação não encontrados")
            void shouldThrowWhenUserAndAuthNotFound() {
                when(authentication.getName()).thenReturn("99");
                // existsById retorna false por padrão para qualquer id — sem stub necessário

                assertThatThrownBy(() -> userService.getUser(99L, authentication))
                        .isInstanceOf(ApplicationException.class)
                        .hasMessageContaining("User not found or Authentication not work");
            }
        }

        // =========================================================
        // updateUser
        // =========================================================
        @Nested
        @DisplayName("updateUser")
        class UpdateUser {

            @Test
            @DisplayName("deve atualizar nome e email com sucesso")
            void shouldUpdateNameAndEmail() {
                UsersUpdateDTO dto = new UsersUpdateDTO("NovoNome", "novo@email.com", null, null);

                // Stub existsById(1L) = true → curto-circuito no &&, exceção não é lançada
                when(repository.existsById(1L)).thenReturn(true);
                when(repository.findById(1L)).thenReturn(Optional.of(userEntity));
                when(repository.save(any(UserEntity.class))).thenReturn(userEntity);

                UsersResponseDTO result = userService.updateUser(1L, dto, authentication);

                assertThat(result).isNotNull();
                verify(repository).save(any(UserEntity.class));
            }

            @Test
            @DisplayName("deve atualizar senha com sucesso")
            void shouldUpdatePassword() {
                UsersUpdateDTO dto = new UsersUpdateDTO(null, null, "novaSenha", null);

                // Stub existsById(1L) = true → curto-circuito no &&, exceção não é lançada
                when(repository.existsById(1L)).thenReturn(true);
                when(repository.findById(1L)).thenReturn(Optional.of(userEntity));
                when(encoder.encode("novaSenha")).thenReturn("newEncodedPassword");
                when(repository.save(any(UserEntity.class))).thenReturn(userEntity);

                UsersResponseDTO result = userService.updateUser(1L, dto, authentication);

                assertThat(result).isNotNull();
                verify(encoder).encode("novaSenha");
            }

            @Test
            @DisplayName("deve lançar exceção quando usuário e autenticação não encontrados")
            void shouldThrowWhenUserAndAuthNotFound() {
                UsersUpdateDTO dto = new UsersUpdateDTO("Nome", null, null, null);

                when(authentication.getName()).thenReturn("99");
                // existsById retorna false por padrão — sem stub necessário

                assertThatThrownBy(() -> userService.updateUser(99L, dto, authentication))
                        .isInstanceOf(ApplicationException.class)
                        .hasMessageContaining("User not found or Authentication not work");
            }
        }

        // =========================================================
        // deleteUser
        // =========================================================
        @Nested
        @DisplayName("deleteUser")
        class DeleteUser {

            @Test
            @DisplayName("deve deletar usuário com sucesso")
            void shouldDeleteUserSuccessfully() {
                when(repository.existsById(1L)).thenReturn(true);

                userService.deleteUser(1L, authentication);

                verify(repository).deleteById(1L);
            }

            @Test
            @DisplayName("deve lançar exceção quando usuário e autenticação não encontrados")
            void shouldThrowWhenUserAndAuthNotFound() {
                when(authentication.getName()).thenReturn("999");
                // existsById retorna false por padrão — sem stub necessário

                assertThatThrownBy(() -> userService.deleteUser(999L, authentication))
                        .isInstanceOf(ApplicationException.class)
                        .hasMessageContaining("User not found or Authentication not work");

                verify(repository, never()).deleteById(anyLong());
            }
        }
    }
}