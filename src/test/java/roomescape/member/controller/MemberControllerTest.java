package roomescape.member.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import roomescape.auth.AuthenticationInterceptor;
import roomescape.auth.AuthorizationExtractor;
import roomescape.auth.JwtTokenProvider;
import roomescape.auth.LoginMemberArgumentResolver;
import roomescape.global.config.WebConfig;
import roomescape.global.exception.BusinessException;
import roomescape.global.exception.ErrorCode;
import roomescape.member.domain.Member;
import roomescape.member.domain.Role;
import roomescape.member.dto.SignupRequest;
import roomescape.member.service.MemberService;

import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MemberController.class)
@Import({WebConfig.class, LoginMemberArgumentResolver.class, AuthenticationInterceptor.class,
        JwtTokenProvider.class, AuthorizationExtractor.class})
class MemberControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    private MemberService memberService;

    private String toJson(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    @Test
    void 회원_가입_요청을_받으면_201과_가입한_회원_정보를_반환한다() throws Exception {
        SignupRequest request = new SignupRequest("new@test.com", "1234", "신규");
        Member saved = new Member(1L, "신규", "new@test.com", "1234", Role.NORMAL, null);
        when(memberService.signup(any())).thenReturn(saved);

        mockMvc.perform(post("/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("new@test.com"))
                .andExpect(jsonPath("$.name").value("신규"))
                .andExpect(jsonPath("$.role").value("NORMAL"));
    }

    @Test
    void 이메일이_중복이면_409와_MEMBER_EMAIL_DUPLICATE를_반환한다() throws Exception {
        SignupRequest request = new SignupRequest("exist@test.com", "1234", "기존");
        when(memberService.signup(any()))
                .thenThrow(new BusinessException(ErrorCode.MEMBER_EMAIL_DUPLICATE));

        mockMvc.perform(post("/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.MEMBER_EMAIL_DUPLICATE.errorCode()));
    }

    @Test
    void 이메일이_빈_문자열이면_400과_INVALID_INPUT을_반환한다() throws Exception {
        SignupRequest request = new SignupRequest("", "1234", "신규");

        mockMvc.perform(post("/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.INVALID_INPUT.errorCode()))
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'email')].message")
                        .value(hasItem("이메일은 필수입니다.")));
    }

    @Test
    void 비밀번호가_빈_문자열이면_400과_INVALID_INPUT을_반환한다() throws Exception {
        SignupRequest request = new SignupRequest("new@test.com", "", "신규");

        mockMvc.perform(post("/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.INVALID_INPUT.errorCode()))
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'password')].message")
                        .value(hasItem("비밀번호는 필수입니다.")));
    }

    @Test
    void 이름이_빈_문자열이면_400과_INVALID_INPUT을_반환한다() throws Exception {
        SignupRequest request = new SignupRequest("new@test.com", "1234", "");

        mockMvc.perform(post("/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.INVALID_INPUT.errorCode()))
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'name')].message")
                        .value(hasItem("이름은 필수입니다.")));
    }

    @Test
    void 모든_필드가_빈_문자열이면_세_필드_에러가_모두_담긴다() throws Exception {
        SignupRequest request = new SignupRequest("", "", "");

        mockMvc.perform(post("/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.INVALID_INPUT.errorCode()))
                .andExpect(jsonPath("$.fieldErrors.length()").value(3));
    }
}
