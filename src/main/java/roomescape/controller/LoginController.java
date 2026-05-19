package roomescape.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import roomescape.domain.Member;
import roomescape.service.MemberService;
import roomescape.session.LoginSessionConst;

@Controller
public class LoginController {

    private final MemberService memberService;

    public LoginController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/login")
    public String loginForm() {
        return "loginForm";
    }

    @PostMapping("/login")
    public String login(@RequestParam String memberId, @RequestParam String password,
            HttpServletRequest request) {

        Member loginMember = memberService.login(memberId, password);

        if (loginMember == null) {
            return "loginForm";
        }

        HttpSession session = request.getSession();
        session.setAttribute(LoginSessionConst.LOGIN_MEMBER_ID, loginMember.getMemberId());

        return "redirect:/";
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        return "redirect:/reservations";
    }
}
