package roomescape.user.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import roomescape.global.RoomEscapeException;
import roomescape.user.application.dto.UserCreateCommand;
import roomescape.user.application.dto.UserResult;
import roomescape.user.application.exception.LoginErrorCode;
import roomescape.user.domain.User;
import roomescape.user.domain.repository.UserRepository;

@RequiredArgsConstructor
@Transactional
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserResult save(UserCreateCommand userCreateCommand) {
        User user = userCreateCommand.toEntity();

        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RoomEscapeException(LoginErrorCode.DUPLICATE_USERNAME);
        }

        User savedUser = userRepository.save(user);

        return UserResult.from(savedUser);
    }
}
