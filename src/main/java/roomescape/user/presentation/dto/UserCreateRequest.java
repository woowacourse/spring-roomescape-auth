package roomescape.user.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import roomescape.user.application.dto.UserCreateCommand;

public record UserCreateRequest(
        @NotBlank(message = "닉네임은 필수입니다.")
        @Size(min = 5, max = 10, message = "닉네임은 5자 이상 10자 이하로 입력해주세요.")
        @Pattern(
                regexp = "^[a-zA-Z0-9]+$",
                message = "닉네임은 영문과 숫자만 사용할 수 있습니다."
        )
        String username,
        @NotBlank(message = "비밀번호는 필수입니다.")
        @Size(min = 5, max = 10, message = "닉네임은 5자 이상 10자 이하로 입력해주세요.")
        @Pattern(
                regexp = "^[a-zA-Z0-9]+$",
                message = "닉네임은 영문과 숫자만 사용할 수 있습니다."
        )
        String password
) {
    public UserCreateCommand toCommand() {
        return new UserCreateCommand(username, password);
    }
}
