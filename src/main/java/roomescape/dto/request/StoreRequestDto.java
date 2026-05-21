package roomescape.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StoreRequestDto(
        @NotBlank String name,
        @NotNull Long managerId
) {
}
