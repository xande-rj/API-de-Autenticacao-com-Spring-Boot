package AlexandreS.authentication.service;

import AlexandreS.authentication.dto.*;
import AlexandreS.authentication.entitys.UserEntity;
import AlexandreS.authentication.enums.Roles;
import AlexandreS.authentication.exception.ApplicationException;
import AlexandreS.authentication.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.repository = userRepository;
        this.encoder = passwordEncoder;
        this.jwt = jwtService;
    }

    public UserResponseDTO registerUser(UserRequestDTO user) throws Exception {
        if (repository.existsByEmail(user.email())) {
            throw new ApplicationException(
                    "Email already exists",
                    HttpStatus.BAD_REQUEST
            );
        }
        UserEntity userSave = new UserEntity();

        userSave.setName(user.name());

        userSave.setPassword(encoder.encode(user.password()));
        userSave.setRole(Roles.USER);
        userSave.setEmail(user.email());

        UserEntity newUser = repository.save(userSave);


        return new UserResponseDTO(
                jwt.generationToken(newUser.getId())
        );
    }

    public LoginResponseDTO loginUser(LoginRequestDTO login) throws Exception {


        if (!repository.existsByEmail(login.email())) {
            throw new ApplicationException("Email does not exist",
                    HttpStatus.BAD_REQUEST);
        }
        UserEntity userDB = repository.findByEmail(login.email()).orElseThrow();


        if (!encoder.matches(login.password(), userDB.getPassword())) {
            throw new ApplicationException("Incorrect password\n",
                    HttpStatus.BAD_REQUEST);

        }

        return new LoginResponseDTO(
                jwt.generationToken(userDB.getId())
        );
    }

    public Page<UsersResponseDTO> getAllUsers(Authentication authentication, Pageable page){
        Long id = Long.parseLong(authentication.getName());

        if(!repository.existsById(id)){
            throw new ApplicationException(
                    "User Authentication not work",
                    HttpStatus.BAD_REQUEST
            );
        }


        if(repository.findById(id).get().getRole() == Roles.ADMIN){
            return repository.findAll(page).map( users ->
                    new UsersResponseDTO(
                            users.getName(),
                            users.getEmail(),
                            users.getRole()
                    ));

        }

        return repository.findAll(page).map( users ->
                new UsersResponseDTO(
                        users.getName(),
                        null,
                        users.getRole()
                ));


    }

    public UsersResponseDTO getUser(Long id,Authentication authentication){
        if(!repository.existsById(id) && ! repository.existsById(Long.parseLong(authentication.getName()))){
            throw new ApplicationException(
                    "User not found or Authentication not work",
                    HttpStatus.BAD_REQUEST
            );
        }
        UserEntity user = repository.findById(id).orElseThrow();
        return new UsersResponseDTO(
                user.getName(),
                user.getEmail(),
                user.getRole()
        );

    }

    public UsersResponseDTO updateUser(Long id, UsersUpdateDTO dto,Authentication authentication){
        if(!repository.existsById(id) && !repository.existsById(Long.parseLong(authentication.getName()))){
            throw new ApplicationException(
                    "User not found or Authentication not work",
                    HttpStatus.BAD_REQUEST
            );
        }

        UserEntity userDb = repository.findById(id).orElseThrow();

        if(dto.name()!= null){
            userDb.setName(dto.name());
        }
        if(dto.email()!= null){
            userDb.setEmail(dto.email());
        }
        if(dto.password()!= null){

            userDb.setName(encoder.encode(dto.password()));
        }
        UserEntity entity = repository.save(userDb);


        return new UsersResponseDTO(
                entity.getName(),
                entity.getEmail(),
                entity.getRole()
        );

    }

    public void deleteUser(Long id,Authentication authentication){
        if(!repository.existsById(id) && !repository.existsById(Long.parseLong(authentication.getName()))){
            throw new ApplicationException(
                    "User not found or Authentication not work",
                    HttpStatus.BAD_REQUEST
            );
        }
        repository.deleteById(id);

    }
}
