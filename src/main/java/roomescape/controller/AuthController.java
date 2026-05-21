package roomescape.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import roomescape.auth.JwtTokenProvider;
import roomescape.auth.LoginMember;
import roomescape.auth.SessionConstants;
import roomescape.controller.dto.LoginMemberResponse;
import roomescape.controller.dto.LoginRequest;
import roomescape.controller.dto.LoginResponse;
import roomescape.domain.Member;
import roomescape.service.AuthService;

@RestController
public class AuthController {

    private final AuthService authService;
    private final JwtTokenProvider tokenProvider;

    public AuthController(AuthService authService, JwtTokenProvider tokenProvider) {
        this.authService = authService;
        this.tokenProvider = tokenProvider;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        Member member = authService.login(request);
        HttpSession session = httpRequest.getSession(true);
        session.setAttribute(SessionConstants.LOGIN_MEMBER_ID, member.getId());
        String accessToken = tokenProvider.createToken(member.getId());
        return ResponseEntity.ok(LoginResponse.of(accessToken, member));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping("/login/check")
    public LoginMemberResponse check(@LoginMember Member member) {
        return LoginMemberResponse.from(member);
    }
}
