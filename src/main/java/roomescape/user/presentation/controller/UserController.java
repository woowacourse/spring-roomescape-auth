package roomescape.user.presentation.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import roomescape.user.application.dto.UserResult;
import roomescape.user.application.service.UserService;
import roomescape.user.presentation.dto.UserResponse;
import roomescape.user.presentation.dto.UserCreateRequest;

@RestController
@RequiredArgsConstructor
@RequestMapping("/join")
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserResponse> save(@Valid @RequestBody UserCreateRequest userCreateRequest) {
        UserResult savedUser = userService.save(userCreateRequest.toCommand());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(UserResponse.from(savedUser));
    }
}
