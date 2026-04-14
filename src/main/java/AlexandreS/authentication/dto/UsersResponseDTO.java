package AlexandreS.authentication.dto;

import AlexandreS.authentication.enums.Roles;
import io.swagger.v3.oas.annotations.media.Schema;

public record UsersResponseDTO(
        @Schema(description = "Name User", example = "Name User")
        String name,
        @Schema(description = "Email User", example = "Email@mail.com")
        String email,
        @Schema(description = "Role User", example = "User / Admin")
        Roles role
) {
}
