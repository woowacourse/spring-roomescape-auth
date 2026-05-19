package roomescape.service;

import org.springframework.stereotype.Service;
import roomescape.domain.User;
import roomescape.dto.auth.LoginRequest;
import roomescape.exception.InvalidLoginException;
import roomescape.infrastructure.JwtTokenProvider;
import roomescape.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository, JwtTokenProvider jwtProvider) {
        this.userRepository = userRepository;
        this.jwtProvider = jwtProvider;
    }

    private final JwtTokenProvider jwtProvider;

    public String login(LoginRequest loginRequest) {
        String username = loginRequest.username();
        String password = loginRequest.password();

        User user = userRepository.findByUsername(username)
                .orElseThrow(InvalidLoginException::new);

        if (!user.getPassword().matches(password)) {
            throw new InvalidLoginException();
        }

        return jwtProvider.createToken(username, user.getRole());
    }

    public User findUserByToken(String token) {
        String username = jwtProvider.getUsername(token);
        return userRepository.findByUsername(username)
                .orElseThrow(InvalidLoginException::new);
    }
}
