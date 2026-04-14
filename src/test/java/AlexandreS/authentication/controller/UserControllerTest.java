package AlexandreS.authentication.controller;

import AlexandreS.authentication.dto.*;
import AlexandreS.authentication.entitys.UserEntity;
import AlexandreS.authentication.enums.Roles;
import AlexandreS.authentication.exception.ApplicationException;
import AlexandreS.authentication.security.SecurityConfig;
import AlexandreS.authentication.service.JwtService;
import AlexandreS.authentication.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc
@Import(SecurityConfig.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService serviceMock;

    @MockitoBean
    private JwtService jwtService;

    private ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @DisplayName("Post /auth/register - retorna UserResponse - 201")
    void testRegisterUserCase0() throws Exception {
        UserRequestDTO data = new UserRequestDTO("test", "test@Email", "testPassword");

        UserResponseDTO responseDTO = new UserResponseDTO("TokenJwt");
        when(serviceMock.registerUser(any(UserRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(data)))
                .andDo(print())
                .andExpect(status().isCreated());

    }

    @Test
    @DisplayName("Post /auth/register - retorna erro pois o email ja existe - 400")
    void testRegisterUserCase1() throws Exception {
        UserRequestDTO data = new UserRequestDTO("test", "testEmail", "testPassword");

        when(serviceMock.registerUser(any(UserRequestDTO.class))).thenThrow(new ApplicationException("Ja existe email", HttpStatus.BAD_REQUEST));

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(data)))
                .andDo(print())
                .andExpect(status().isBadRequest());

    }

    @Test
    @DisplayName("Post /auth/login - retorna loginResponse - 200")
    void testLoginUserCase0() throws Exception {
        LoginRequestDTO data = new LoginRequestDTO("test@Email", "testPassword");

        LoginResponseDTO responseDTO = new LoginResponseDTO("TokenJwt");
        when(serviceMock.loginUser(any(LoginRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(data)))
                .andDo(print())
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Post /auth/login - retorna erro pois email nao existe - 400")
    void testLoginUserCase1() throws Exception {
        LoginRequestDTO data = new LoginRequestDTO("testEmail", "testPassword");

        when(serviceMock.loginUser(any(LoginRequestDTO.class))).thenThrow(new ApplicationException("Email nao existe", HttpStatus.BAD_REQUEST));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(data)))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Post /auth/login - retorna erro pois a senha esta incorreta - 400")
    void testLoginUserCase2() throws Exception {
        LoginRequestDTO data = new LoginRequestDTO("testEmail", "testPassword");

        when(serviceMock.loginUser(any(LoginRequestDTO.class))).thenThrow(new ApplicationException("Senha incorreta", HttpStatus.BAD_REQUEST));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(data)))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Get /users - retorna List UsersResponseDTO - 200")
    @WithMockUser
    void testGetUsersCase0() throws Exception {

        Page<UsersResponseDTO> list = new PageImpl<>(List.of(
                new UsersResponseDTO("Test Name2", "email@test.com", Roles.USER),
                new UsersResponseDTO("Test Name", "email2@test.com", Roles.USER)
        ));
        when(serviceMock.getAllUsers(any(),any(Pageable.class))).thenReturn(list);

        mockMvc.perform(get("/users"))
                .andDo(print())
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    @DisplayName("Get /users - retorna erro de Authentication - 400")
    @WithMockUser
    void testGetUsersCase1() throws Exception {


        when(serviceMock.getAllUsers(any(),any(Pageable.class))).thenThrow(new ApplicationException("User Authentication not work", HttpStatus.BAD_REQUEST));

        mockMvc.perform(get("/users"))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Get /users - retorna erro isEmpty() - 400")
    @WithMockUser
    void testGetUsersCase2() throws Exception {

        when(serviceMock.getAllUsers(any(),any(Pageable.class))).thenThrow(new ApplicationException("Users not found", HttpStatus.BAD_REQUEST));

        mockMvc.perform(get("/users"))
                .andExpect(jsonPath("$.message").value("Users not found"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Get /users/{id} - retorna UsersResponseDTO - 200")
    @WithMockUser
    void testGetUsersCase3() throws Exception {
        UsersResponseDTO entity = new UsersResponseDTO("Test Name2", "email@test.com", Roles.USER);

        when(serviceMock.getUser(anyLong(), any())).thenReturn(entity);

        mockMvc.perform(get("/users/1"))
                .andDo(print())
                .andExpect(jsonPath("$.name").value("Test Name2"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Get /users/{id} - retorna erro de Authentication - 400")
    @WithMockUser
    void testGetUsersCase4() throws Exception {

        when(serviceMock.getUser(anyLong(), any())).thenThrow(new ApplicationException("User not found or Authentication not work", HttpStatus.BAD_REQUEST));

        mockMvc.perform(get("/users/1"))
                .andDo(print())
                .andExpect(jsonPath("$.message").value("User not found or Authentication not work"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Put /users/{id} - retorna new UsersResponseDTO atualizando todos os campos - 200")
    @WithMockUser
    void testPutUsersCase0() throws Exception {
        UsersUpdateDTO dto = new UsersUpdateDTO("New Name", "New@Email.com", "new Passoword", Roles.USER);
        UsersResponseDTO responseDTO = new UsersResponseDTO("New Name", "New@Email.com", Roles.USER);

        when(serviceMock.updateUser(anyLong(), any(UsersUpdateDTO.class), any())).thenReturn(responseDTO);

        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andDo(print())
                .andExpect(jsonPath("$.email").value("New@Email.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Name"));

    }

    @Test
    @DisplayName("Put /users/{id} - retorna new UsersResponseDTO atualizando parcialmente os campos - 200")
    @WithMockUser
    void testPutUsersCase1() throws Exception {
        UsersUpdateDTO dto = new UsersUpdateDTO("New Name", null, null, null);
        UsersResponseDTO responseDTO = new UsersResponseDTO("New Name", "User@Email.com", Roles.USER);
        when(serviceMock.updateUser(anyLong(), any(UsersUpdateDTO.class), any())).thenReturn(responseDTO);

        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andDo(print())
                .andExpect(jsonPath("$.email").value("User@Email.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Name"));

    }

    @Test
    @DisplayName("Put /users/{id} - retorna erro de Authentication - 400")
    @WithMockUser
    void testPutUsersCase2() throws Exception {
        UsersUpdateDTO dto = new UsersUpdateDTO("New Name", "New@Email.com", "new Passoword", Roles.USER);

        when(serviceMock.updateUser(anyLong(), any(UsersUpdateDTO.class), any())).thenThrow(new ApplicationException("User not found or Authentication not work", HttpStatus.BAD_REQUEST));

        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))

                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("User not found or Authentication not work"));

    }

    @Test
    @DisplayName("Delete /users/{id} - deve Deletar e retornar 204")
    @WithMockUser
    void testDeleteUsersCase0() throws Exception {
        doNothing().when(serviceMock).deleteUser(anyLong(), any());

        mockMvc.perform(delete("/users/1"))
                .andDo(print())
                .andExpect(status().isNoContent());
        verify(serviceMock).deleteUser(anyLong(), any());
    }

    @Test
    @DisplayName("Delete /users/{id} - retorna erro de Authentication - 400")
    @WithMockUser
    void testDeleteUsersCase1() throws Exception {
        doThrow(new ApplicationException("User not found or Authentication not work", HttpStatus.BAD_REQUEST)).when(serviceMock).deleteUser(anyLong(), any());

        mockMvc.perform(delete("/users/1"))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

}