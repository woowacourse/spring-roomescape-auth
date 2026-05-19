package roomescape.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import roomescape.auth.CookieTokenExtractor;
import roomescape.auth.JwtTokenProvider;
import roomescape.auth.LoginMember;
import roomescape.controller.dto.ReservationUpdateRequest;
import roomescape.controller.dto.UserReservationRequest;
import roomescape.service.UserReservationService;
import roomescape.service.dto.ReservationResult;
import roomescape.service.dto.ReservationTimeResult;
import roomescape.service.dto.ThemeResult;

@WebMvcTest(UserReservationController.class)
@Import({JwtTokenProvider.class, CookieTokenExtractor.class})
class UserReservationControllerTest {

    private static final LoginMember LOGIN_MEMBER = new LoginMember(1L, "카프카", "kafka@roomescape.com");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private UserReservationService userReservationService;

    private Cookie tokenCookie;

    @BeforeEach
    void setUp() {
        tokenCookie = new Cookie("token", jwtTokenProvider.createToken(LOGIN_MEMBER));
    }

    @Test
    @DisplayName("GET /user/reservations - 로그인한 회원의 예약 목록을 반환한다")
    void list() throws Exception {
        given(userReservationService.findByMember(1L)).willReturn(List.of(sampleResult()));

        mockMvc.perform(get("/user/reservations").cookie(tokenCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].name").value("카프카"));
    }

    @Test
    @DisplayName("GET /user/reservations - 로그인하지 않으면 401을 반환한다")
    void list_unauthenticated() throws Exception {
        mockMvc.perform(get("/user/reservations"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /user/reservations - 로그인한 사용자 기준으로 예약을 생성한다")
    void create() throws Exception {
        given(userReservationService.create(any())).willReturn(sampleResult());
        UserReservationRequest request = new UserReservationRequest(LocalDate.of(2099, 12, 31), 1L, 1L);

        mockMvc.perform(post("/user/reservations")
                        .cookie(tokenCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("카프카"));
    }

    @Test
    @DisplayName("POST /user/reservations - 날짜가 없으면 400을 반환한다")
    void create_invalid() throws Exception {
        UserReservationRequest request = new UserReservationRequest(null, 1L, 1L);

        mockMvc.perform(post("/user/reservations")
                        .cookie(tokenCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /user/reservations - 로그인하지 않으면 401을 반환한다")
    void create_unauthenticated() throws Exception {
        UserReservationRequest request = new UserReservationRequest(LocalDate.of(2099, 12, 31), 1L, 1L);

        mockMvc.perform(post("/user/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("PATCH /user/reservations/{id} - 유효한 요청이면 예약을 변경한다")
    void update() throws Exception {
        given(userReservationService.update(any())).willReturn(sampleResult());
        ReservationUpdateRequest request = new ReservationUpdateRequest(LocalDate.of(2099, 12, 31), 1L);

        mockMvc.perform(patch("/user/reservations/1")
                        .cookie(tokenCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("카프카"));
    }

    @Test
    @DisplayName("DELETE /user/reservations/{id} - 예약을 취소하면 204를 반환한다")
    void cancel() throws Exception {
        mockMvc.perform(delete("/user/reservations/1").cookie(tokenCookie))
                .andExpect(status().isNoContent());
    }

    private ReservationResult sampleResult() {
        return new ReservationResult(
                1L, "카프카", LocalDate.of(2099, 12, 31),
                new ReservationTimeResult(1L, LocalTime.of(10, 0)),
                new ThemeResult(1L, "무인도 탈출", "설명", "https://example.com/thumb.jpg")
        );
    }
}