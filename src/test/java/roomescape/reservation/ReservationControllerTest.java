package roomescape.reservation;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willDoNothing;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import roomescape.auth.JwtTokenProvider;
import roomescape.exception.ErrorReason;
import roomescape.exception.RoomescapeException;
import roomescape.member.Member;
import roomescape.member.Role;
import roomescape.member.repository.MemberRepository;
import roomescape.reservation.dto.ReservationResponse;

@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ReservationService reservationService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private MemberRepository memberRepository;

    private final Member member = new Member(1L, "user1@test.com", "password1", "매트", Role.USER);

    @BeforeEach
    void setUp() {
        given(jwtTokenProvider.parseFromAuthorizationHeader(any())).willReturn(1L);
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
    }

    @Test
    void 예약_조회() throws Exception {
        given(reservationService.read()).willReturn(List.of());

        mockMvc.perform(get("/api/reservations")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer test-token"))
                .andExpect(status().isOk());
    }

    @Test
    void 예약_추가() throws Exception {
        Map<String, Object> reservation = new HashMap<>();
        reservation.put("themeId", 1);
        reservation.put("date", "2026-12-31");
        reservation.put("timeId", 1);

        given(reservationService.create(any(), any()))
                .willReturn(new ReservationResponse(1L, "매트", null,
                        LocalDate.of(2026, 12, 31), null));

        mockMvc.perform(post("/api/reservations")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reservation)))
                .andExpect(status().isCreated());
    }

    @Test
    void 예약_삭제() throws Exception {
        willDoNothing().given(reservationService).delete(1L, member);

        mockMvc.perform(delete("/api/reservations/1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer test-token"))
                .andExpect(status().isNoContent());
    }

    @Test
    void 빈값으로_예약_추가시_400() throws Exception {
        Map<String, Object> params = new HashMap<>();
        params.put("themeId", null);
        params.put("date", null);
        params.put("timeId", null);

        mockMvc.perform(post("/api/reservations")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(params)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 존재하지_않는_예약_삭제시_404() throws Exception {
        willThrow(new RoomescapeException(ErrorReason.RESERVATION_NOT_FOUND))
                .given(reservationService).delete(0L, member);

        mockMvc.perform(delete("/api/reservations/0")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer test-token"))
                .andExpect(status().isNotFound());
    }

    @Test
    void 이미_존재하는_예약_추가시_409() throws Exception {
        Map<String, Object> reservation = new HashMap<>();
        reservation.put("themeId", 1);
        reservation.put("date", "2026-05-10");
        reservation.put("timeId", 1);

        willThrow(new RoomescapeException(ErrorReason.RESERVATION_DUPLICATE))
                .given(reservationService).create(any(), any());

        mockMvc.perform(post("/api/reservations")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reservation)))
                .andExpect(status().isConflict());
    }
}
