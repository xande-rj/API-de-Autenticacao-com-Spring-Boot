package AlexandreS.authentication.dto;

import AlexandreS.authentication.enums.Roles;
import io.swagger.v3.oas.annotations.media.Schema;

public record UserResponseDTO(

        @Schema(description = "Token return jwt")
        String  token
) {
}
