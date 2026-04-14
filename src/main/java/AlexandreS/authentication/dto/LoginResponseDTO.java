package AlexandreS.authentication.dto;

import AlexandreS.authentication.enums.Roles;
import io.swagger.v3.oas.annotations.media.Schema;

public record LoginResponseDTO(
        @Schema(description = "Token return Jwt")
        String  token
) {
}
