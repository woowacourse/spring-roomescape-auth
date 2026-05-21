package roomescape.reservation.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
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
import roomescape.auth.ManagerAuthorizationInterceptor;
import roomescape.auth.dto.LoginMemberInfo;
import roomescape.global.config.WebConfig;
import roomescape.store.domain.Store;
import roomescape.global.exception.BusinessException;
import roomescape.global.exception.ErrorCode;
import roomescape.member.domain.Member;
import roomescape.member.domain.Role;
import roomescape.reservation.domain.Reservation;
import roomescape.reservation.dto.ReservationCreateRequest;
import roomescape.reservation.dto.ReservationUpdateRequest;
import roomescape.reservation.service.ReservationService;
import roomescape.theme.domain.Theme;
import roomescape.time.domain.ReservationTime;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReservationController.class)
@Import({WebConfig.class, LoginMemberArgumentResolver.class, AuthenticationInterceptor.class,
        ManagerAuthorizationInterceptor.class, JwtTokenProvider.class, AuthorizationExtractor.class})
class ReservationControllerTest {

    private static final Store GANGNAM = new Store(1L, "강남점");

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private ReservationService reservationService;

    private final Member loginMember = new Member(1L, "어셔", "test@test.com", "1234", Role.NORMAL, null);
    private String accessToken;

    @BeforeEach
    void setUp() {
        accessToken = jwtTokenProvider.createToken(loginMember);
    }

    private String bearerToken() {
        return "Bearer " + accessToken;
    }

    private String toJson(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    // ===== 예약 생성 =====

    @Test
    void 로그인하지_않고_예약_생성_요청을_보내면_401과_UNAUTHORIZED를_반환한다() throws Exception {
        ReservationCreateRequest request = new ReservationCreateRequest(
                LocalDate.of(2026, 6, 1), 1L, 1L);

        mockMvc.perform(post("/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.UNAUTHORIZED.errorCode()));
    }

    @Test
    void 예약_생성_요청을_받으면_DTO와_로그인_사용자를_Service에_전달하고_결과를_반환한다() throws Exception {
        ReservationCreateRequest request = new ReservationCreateRequest(
                LocalDate.of(2026, 5, 6), 1L, 1L);
        Reservation created = new Reservation(1L, loginMember, LocalDate.of(2026, 5, 6),
                new ReservationTime(1L, LocalTime.of(18, 0)),
                new Theme(1L, "공포방", "무서운방입니다.", "image-url", GANGNAM));
        when(reservationService.createReservation(any(), any(), any(), any())).thenReturn(created);

        mockMvc.perform(post("/reservations")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.member.name").value("어셔"))
                .andExpect(jsonPath("$.date").value("2026-05-06"))
                .andExpect(jsonPath("$.time.id").value(1))
                .andExpect(jsonPath("$.time.startAt").value("18:00"))
                .andExpect(jsonPath("$.theme.name").value("공포방"));
    }

    @Test
    void 중복_예약_요청_시_409를_반환한다() throws Exception {
        ReservationCreateRequest request = new ReservationCreateRequest(
                LocalDate.of(2026, 5, 10), 1L, 1L);
        when(reservationService.createReservation(any(), any(), any(), any()))
                .thenThrow(new BusinessException(ErrorCode.RESERVATION_DUPLICATE));

        mockMvc.perform(post("/reservations")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.RESERVATION_DUPLICATE.errorCode()));
    }

    @Test
    void 예약_날짜가_null이면_400과_INVALID_INPUT을_반환한다() throws Exception {
        ReservationCreateRequest request = new ReservationCreateRequest(null, 1L, 1L);

        mockMvc.perform(post("/reservations")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.INVALID_INPUT.errorCode()))
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'date')].message")
                        .value(hasItem("예약 날짜는 필수입니다.")));
    }

    @Test
    void 여러_필드가_동시에_잘못되면_모든_필드_에러가_담긴다() throws Exception {
        ReservationCreateRequest request = new ReservationCreateRequest(null, null, null);

        mockMvc.perform(post("/reservations")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.INVALID_INPUT.errorCode()))
                .andExpect(jsonPath("$.fieldErrors.length()").value(3));
    }

    // ===== 예약 조회 =====

    @Test
    void 로그인한_사용자가_자신의_예약을_조회하면_예약_목록을_반환한다() throws Exception {
        List<Reservation> reservations = List.of(
                new Reservation(1L, loginMember, LocalDate.of(2026, 5, 6),
                        new ReservationTime(1L, LocalTime.of(18, 0)),
                        new Theme(1L, "공포방", "무서운방입니다.", "image-url", GANGNAM)),
                new Reservation(2L, loginMember, LocalDate.of(2026, 5, 8),
                        new ReservationTime(2L, LocalTime.of(20, 0)),
                        new Theme(2L, "추리방", "추리하는방입니다.", "image-url2", GANGNAM))
        );
        when(reservationService.getMemberReservations(any(LoginMemberInfo.class))).thenReturn(reservations);

        mockMvc.perform(get("/reservations").header("Authorization", bearerToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].member.name").value("어셔"))
                .andExpect(jsonPath("$[0].date").value("2026-05-06"))
                .andExpect(jsonPath("$[1].date").value("2026-05-08"));
    }

    @Test
    void 로그인하지_않고_예약_조회_요청을_보내면_401을_반환한다() throws Exception {
        mockMvc.perform(get("/reservations"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.UNAUTHORIZED.errorCode()));
    }

    // ===== 예약 취소 =====

    @Test
    void 본인_예약_취소_요청을_받으면_204를_반환한다() throws Exception {
        mockMvc.perform(delete("/reservations/1").header("Authorization", bearerToken()))
                .andExpect(status().isNoContent());

        verify(reservationService, times(1)).cancelMemberReservation(eq(1L), any(LoginMemberInfo.class));
    }

    @Test
    void 존재하지_않는_예약_취소요청이_오면_404와_RESERVATION_NOT_FOUND를_반환한다() throws Exception {
        doThrow(new BusinessException(ErrorCode.RESERVATION_NOT_FOUND))
                .when(reservationService).cancelMemberReservation(any(), any());

        mockMvc.perform(delete("/reservations/1").header("Authorization", bearerToken()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.RESERVATION_NOT_FOUND.errorCode()));
    }

    @Test
    void 본인이_아닌_예약_취소요청이_오면_403과_RESERVATION_FORBIDDEN을_반환한다() throws Exception {
        doThrow(new BusinessException(ErrorCode.RESERVATION_FORBIDDEN))
                .when(reservationService).cancelMemberReservation(any(), any());

        mockMvc.perform(delete("/reservations/1").header("Authorization", bearerToken()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.RESERVATION_FORBIDDEN.errorCode()));
    }

    @Test
    void 이미_시간이_지난_예약_취소_요청이_오면_400과_RESERVATION_EXPIRED를_반환한다() throws Exception {
        doThrow(new BusinessException(ErrorCode.RESERVATION_EXPIRED))
                .when(reservationService).cancelMemberReservation(any(), any());

        mockMvc.perform(delete("/reservations/1").header("Authorization", bearerToken()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.RESERVATION_EXPIRED.errorCode()));
    }

    @Test
    void 로그인하지_않고_예약_취소_요청을_보내면_401을_반환한다() throws Exception {
        mockMvc.perform(delete("/reservations/1"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.UNAUTHORIZED.errorCode()));
    }

    // ===== 예약 변경 =====

    @Test
    void 본인_예약_변경_요청을_받으면_200과_변경된_예약을_반환한다() throws Exception {
        ReservationUpdateRequest request = new ReservationUpdateRequest(
                LocalDate.of(2026, 5, 25), 2L);
        Reservation updated = new Reservation(1L, loginMember, LocalDate.of(2026, 5, 25),
                new ReservationTime(2L, LocalTime.of(14, 0)),
                new Theme(1L, "공포방", "무서운방입니다.", "image-url", GANGNAM));
        when(reservationService.updateMemberReservation(any(), any(), any(), any()))
                .thenReturn(updated);

        mockMvc.perform(patch("/reservations/1")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.member.name").value("어셔"))
                .andExpect(jsonPath("$.date").value("2026-05-25"))
                .andExpect(jsonPath("$.time.id").value(2));
    }

    @Test
    void 존재하지_않는_예약을_변경하면_404와_RESERVATION_NOT_FOUND를_반환한다() throws Exception {
        ReservationUpdateRequest request = new ReservationUpdateRequest(
                LocalDate.of(2026, 5, 25), 2L);
        when(reservationService.updateMemberReservation(any(), any(), any(), any()))
                .thenThrow(new BusinessException(ErrorCode.RESERVATION_NOT_FOUND));

        mockMvc.perform(patch("/reservations/999")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.RESERVATION_NOT_FOUND.errorCode()));
    }

    @Test
    void 본인이_아닌_예약을_변경하면_403과_RESERVATION_FORBIDDEN을_반환한다() throws Exception {
        ReservationUpdateRequest request = new ReservationUpdateRequest(
                LocalDate.of(2026, 5, 25), 2L);
        when(reservationService.updateMemberReservation(any(), any(), any(), any()))
                .thenThrow(new BusinessException(ErrorCode.RESERVATION_FORBIDDEN));

        mockMvc.perform(patch("/reservations/1")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.RESERVATION_FORBIDDEN.errorCode()));
    }

    @Test
    void 이미_날짜와_시간_지난_예약을_변경하면_400과_RESERVATION_EXPIRED를_반환한다() throws Exception {
        ReservationUpdateRequest request = new ReservationUpdateRequest(
                LocalDate.of(2026, 5, 25), 2L);
        when(reservationService.updateMemberReservation(any(), any(), any(), any()))
                .thenThrow(new BusinessException(ErrorCode.RESERVATION_EXPIRED));

        mockMvc.perform(patch("/reservations/1")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.RESERVATION_EXPIRED.errorCode()));
    }

    @Test
    void 변경하려는_일시에_다른_예약이_있으면_409와_RESERVATION_DUPLICATE를_반환한다() throws Exception {
        ReservationUpdateRequest request = new ReservationUpdateRequest(
                LocalDate.of(2026, 5, 25), 2L);
        when(reservationService.updateMemberReservation(any(), any(), any(), any()))
                .thenThrow(new BusinessException(ErrorCode.RESERVATION_DUPLICATE));

        mockMvc.perform(patch("/reservations/1")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.RESERVATION_DUPLICATE.errorCode()));
    }

    @Test
    void 변경_요청의_body에_date가_없으면_400과_INVALID_INPUT을_반환한다() throws Exception {
        ReservationUpdateRequest request = new ReservationUpdateRequest(null, 2L);

        mockMvc.perform(patch("/reservations/1")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.INVALID_INPUT.errorCode()))
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'date')].message")
                        .value(hasItem("예약 날짜는 필수입니다.")));
    }

    @Test
    void 로그인하지_않고_예약_변경_요청을_보내면_401을_반환한다() throws Exception {
        ReservationUpdateRequest request = new ReservationUpdateRequest(
                LocalDate.of(2026, 5, 25), 2L);

        mockMvc.perform(patch("/reservations/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.UNAUTHORIZED.errorCode()));
    }
}
