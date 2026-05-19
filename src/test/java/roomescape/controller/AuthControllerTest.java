package roomescape.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import roomescape.auth.CookieTokenExtractor;
import roomescape.auth.JwtTokenProvider;
import roomescape.auth.LoginMember;
import roomescape.auth.exception.AuthenticationException;
import roomescape.controller.dto.LoginRequest;
import roomescape.service.AuthService;

@WebMvcTest(AuthController.class)
@Import({JwtTokenProvider.class, CookieTokenExtractor.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private AuthService authService;

    @Test
    @DisplayName("POST /login - 인증에 성공하면 HttpOnly 토큰 쿠키를 내려준다")
    void login() throws Exception {
        given(authService.login("kafka@roomescape.com", "password")).willReturn("issued-token");
        LoginRequest request = new LoginRequest("kafka@roomescape.com", "password");

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("token=issued-token")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("HttpOnly")));
    }

    @Test
    @DisplayName("POST /login - 인증에 실패하면 401을 반환한다")
    void login_fail() throws Exception {
        given(authService.login(anyString(), anyString()))
                .willThrow(new AuthenticationException("이메일 또는 비밀번호가 올바르지 않습니다."));
        LoginRequest request = new LoginRequest("kafka@roomescape.com", "wrong");

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /login - 이메일이 비어 있으면 400을 반환한다")
    void login_invalid() throws Exception {
        LoginRequest request = new LoginRequest("", "password");

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /logout - 토큰 쿠키를 만료시킨다")
    void logout() throws Exception {
        mockMvc.perform(post("/logout"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Max-Age=0")));
    }

    @Test
    @DisplayName("GET /login/check - 유효한 토큰 쿠키면 로그인 회원 정보를 반환한다")
    void checkLogin() throws Exception {
        String token = jwtTokenProvider.createToken(new LoginMember(1L, "카프카", "kafka@roomescape.com"));

        mockMvc.perform(get("/login/check").cookie(new Cookie("token", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("카프카"))
                .andExpect(jsonPath("$.email").value("kafka@roomescape.com"));
    }

    @Test
    @DisplayName("GET /login/check - 토큰 쿠키가 없으면 401을 반환한다")
    void checkLogin_noCookie() throws Exception {
        mockMvc.perform(get("/login/check"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /login/check - 토큰이 유효하지 않으면 401을 반환한다")
    void checkLogin_invalidCookie() throws Exception {
        mockMvc.perform(get("/login/check").cookie(new Cookie("token", "garbage")))
                .andExpect(status().isUnauthorized());
    }
}