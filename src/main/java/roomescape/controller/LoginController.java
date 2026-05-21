package roomescape.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import roomescape.TokenProvider;
import roomescape.domain.Member;
import roomescape.dto.LoginRequest;
import roomescape.dto.LoginResponse;
import roomescape.exception.UnauthorizedException;
import roomescape.service.MemberService;

@Controller
public class LoginController {

    private final MemberService memberService;
    private final TokenProvider tokenProvider;

    public LoginController(MemberService memberService, TokenProvider tokenProvider) {
        this.memberService = memberService;
        this.tokenProvider = tokenProvider;
    }

    @GetMapping("/login")
    public String loginForm() {
        return "loginForm";
    }

    @PostMapping("/login")
    @ResponseBody
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {

        Member loginMember = memberService.login(request.memberId(), request.password());

        if (loginMember == null) {
            throw new UnauthorizedException();
        }

        String accessToken = tokenProvider.createToken(loginMember.getMemberId());
        return ResponseEntity.ok(new LoginResponse(accessToken));
    }

    @PostMapping("/logout")
    @ResponseBody
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent().build();
    }
}
