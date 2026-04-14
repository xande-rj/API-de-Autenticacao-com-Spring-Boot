package AlexandreS.authentication.dto;

import AlexandreS.authentication.enums.Roles;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserRequestDTO(
        @NotBlank(message = "Please do not leave blank.")
        @Schema(description = "Name User", example = "Name Example")
        String name,
        @NotBlank(message = "Please do not leave blank.")
        @Email(message = "You must maintain the standard email address xx@xx.com")
        @Schema(description = "Email User", example = "Email@mail.com")
        String email,
        @NotBlank(message = "Please do not leave blank.")
        @Schema(description = "Password User", example = "PasswordUser")
        String password
) {
}
