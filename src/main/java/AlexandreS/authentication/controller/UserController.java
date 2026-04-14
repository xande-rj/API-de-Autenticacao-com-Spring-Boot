package AlexandreS.authentication.controller;

import AlexandreS.authentication.dto.*;
import AlexandreS.authentication.entitys.UserEntity;
import AlexandreS.authentication.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
public class UserController {

    private final UserService service;

    public UserController(UserService userService) {
        this.service = userService;
    }

    @Operation(summary = "Route register new User")
    @PostMapping("/auth/register")
    public ResponseEntity<UserResponseDTO> registerUser(@RequestBody @Valid UserRequestDTO user) throws Exception {
        return new ResponseEntity<>(service.registerUser(user), HttpStatus.CREATED);
    }

    @Operation(summary = "Route for login User")
    @PostMapping("/auth/login")
    public ResponseEntity<LoginResponseDTO> loginUser(@RequestBody @Valid LoginRequestDTO login) throws Exception {
        return new ResponseEntity<>(service.loginUser(login), HttpStatus.OK);
    }

    @Operation(summary = "Route for get All Users")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/users")
    public Page<UsersResponseDTO> getAllUsers(Authentication authentication,
                                        @RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "5") int size){
        Pageable pageable = PageRequest.of(page, size);
        return service.getAllUsers(authentication,pageable);

    }

    @Operation(summary = "Route for get User by id")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/users/{id}")
    public ResponseEntity<UsersResponseDTO> getById(@PathVariable Long id,Authentication authentication){
        return  new ResponseEntity<>(service.getUser(id,authentication),HttpStatus.OK);

    }

    @Operation(summary = "Route for update User By id")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/users/{id}")
    public ResponseEntity<UsersResponseDTO> updateUser(@PathVariable Long id,@RequestBody @Valid UsersUpdateDTO user,Authentication authentication){
        return  new ResponseEntity<>(service.updateUser(id,user,authentication), HttpStatus.OK);
    }

    @Operation(summary = "Route for delete User")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id,Authentication authentication){
        service.deleteUser(id,authentication);
        return  new ResponseEntity<Void>(HttpStatus.NO_CONTENT);

    }


}
