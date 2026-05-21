package roomescape.reservation.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import roomescape.auth.dto.LoginMemberInfo;
import roomescape.global.exception.BusinessException;
import roomescape.global.exception.ErrorCode;
import roomescape.member.domain.Member;
import roomescape.member.domain.Role;
import roomescape.member.repository.MemberRepository;
import roomescape.reservation.domain.Reservation;
import roomescape.reservation.repository.ReservationRepository;
import roomescape.store.domain.Store;
import roomescape.theme.domain.Theme;
import roomescape.theme.repository.ThemeRepository;
import roomescape.time.domain.ReservationTime;
import roomescape.time.repository.ReservationTimeRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private ReservationTimeRepository reservationTimeRepository;

    @Mock
    private ThemeRepository themeRepository;

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private ReservationService reservationService;

    private final Store gangnam = new Store(1L, "강남점");
    private final Store hongdae = new Store(2L, "홍대점");
    private final Member member = new Member(1L, "어셔", "email", "password", Role.NORMAL, null);
    private final LoginMemberInfo loginMember = new LoginMemberInfo(1L, "어셔", "email", Role.NORMAL, null);
    private final LoginMemberInfo otherMember = new LoginMemberInfo(2L, "레서", "other@test.com", Role.NORMAL, null);
    private final LoginMemberInfo gangnamManager = new LoginMemberInfo(10L, "어셔관리자", "admin@test.com", Role.ADMIN, 1L);
    private final LoginMemberInfo hongdaeManager = new LoginMemberInfo(20L, "홍대관리자", "h@test.com", Role.ADMIN, 2L);

    private Theme gangnamTheme(Long id) {
        return new Theme(id, "공포방", "무서운방입니다.", "image-url", gangnam);
    }

    @Test
    void 매니저는_자기_매장의_예약만_조회한다() {
        List<Reservation> reservations = List.of(
                new Reservation(1L, member, LocalDate.now().plusDays(1),
                        new ReservationTime(1L, LocalTime.of(10, 0)),
                        gangnamTheme(1L))
        );
        when(reservationRepository.findByManagerStoreId(1L)).thenReturn(reservations);

        List<Reservation> result = reservationService.getReservationsByManager(gangnamManager);

        verify(reservationRepository).findByManagerStoreId(1L);
        assertThat(result).isSameAs(reservations);
    }

    @Test
    void 예약을_생성하면_시간과_테마를_조회하고_예약을_저장한_뒤_예약을_반환한다() {
        ReservationTime time = new ReservationTime(1L, LocalTime.of(10, 0));
        Theme theme = gangnamTheme(2L);
        Reservation reservation = new Reservation(1L, member, LocalDate.now().plusDays(1), time, theme);

        when(memberRepository.findById(any())).thenReturn(Optional.of(member));
        when(reservationTimeRepository.findById(any())).thenReturn(Optional.of(time));
        when(themeRepository.findById(any())).thenReturn(Optional.of(theme));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        Reservation result = reservationService.createReservation(
                loginMember, LocalDate.now().plusDays(1), 1L, 2L);

        verify(reservationRepository).save(any(Reservation.class));
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getMember()).isEqualTo(member);
        assertThat(result.getDate()).isEqualTo(LocalDate.now().plusDays(1));
        assertThat(result.getTime()).isSameAs(time);
        assertThat(result.getTheme()).isSameAs(theme);
    }

    @Test
    void 존재하지_않는_시간으로_예약을_생성하면_예외가_발생하고_예약을_저장하지_않는다() {
        when(memberRepository.findById(any())).thenReturn(Optional.of(member));
        when(reservationTimeRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.createReservation(
                loginMember, LocalDate.of(2026, 5, 10), 999L, 2L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESERVATION_TIME_NOT_FOUND);

        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    void 매니저가_자기_매장의_예약을_삭제하면_삭제된다() {
        Reservation reservation = new Reservation(
                1L, member, LocalDate.now().plusDays(1),
                new ReservationTime(1L, LocalTime.of(10, 0)),
                gangnamTheme(1L)
        );
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        reservationService.deleteReservationByManager(gangnamManager, 1L);

        verify(reservationRepository).deleteById(1L);
    }

    @Test
    void 매니저가_다른_매장의_예약을_삭제하려_하면_FORBIDDEN_예외가_발생한다() {
        Reservation reservation = new Reservation(
                1L, member, LocalDate.now().plusDays(1),
                new ReservationTime(1L, LocalTime.of(10, 0)),
                gangnamTheme(1L)
        );
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.deleteReservationByManager(hongdaeManager, 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.FORBIDDEN);

        verify(reservationRepository, never()).deleteById(any());
    }

    @Test
    void 존재하지_않는_예약을_매니저가_삭제하면_RESERVATION_NOT_FOUND_예외가_발생한다() {
        when(reservationRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.deleteReservationByManager(gangnamManager, 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESERVATION_NOT_FOUND);
    }

    @Test
    void 동일한테마_동일한시간대에_예약이_존재할_때_예약_시_예외를_반환한다() {
        ReservationTime time = new ReservationTime(1L, LocalTime.of(10, 0));
        Theme theme = gangnamTheme(1L);
        when(memberRepository.findById(any())).thenReturn(Optional.of(member));
        when(reservationTimeRepository.findById(any())).thenReturn(Optional.of(time));
        when(themeRepository.findById(1L)).thenReturn(Optional.of(theme));
        when(reservationRepository.existsByDateAndTimeIdAndThemeId(LocalDate.now().plusDays(1), 1L, 1L))
                .thenReturn(true);

        assertThatThrownBy(() -> reservationService.createReservation(
                loginMember, LocalDate.now().plusDays(1), 1L, 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESERVATION_DUPLICATE);

        verify(reservationRepository, never()).save(any());
    }

    @Test
    void 과거_날짜로_예약을_생성하면_예외가_발생한다() {
        ReservationTime time = new ReservationTime(1L, LocalTime.of(10, 0));
        Theme theme = gangnamTheme(1L);
        when(memberRepository.findById(any())).thenReturn(Optional.of(member));
        when(reservationTimeRepository.findById(any())).thenReturn(Optional.of(time));
        when(themeRepository.findById(any())).thenReturn(Optional.of(theme));

        assertThatThrownBy(() -> reservationService.createReservation(
                loginMember, LocalDate.now().minusDays(1), 1L, 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESERVATION_PAST_DATETIME);

        verify(reservationRepository, never()).save(any());
    }

    @Test
    void 오늘_날짜_지난_시간으로_예약을_생성하면_예외가_발생한다() {
        ReservationTime time = new ReservationTime(1L, LocalTime.MIN);  // 00:00
        Theme theme = gangnamTheme(1L);
        when(memberRepository.findById(any())).thenReturn(Optional.of(member));
        when(reservationTimeRepository.findById(any())).thenReturn(Optional.of(time));
        when(themeRepository.findById(any())).thenReturn(Optional.of(theme));

        assertThatThrownBy(() -> reservationService.createReservation(
                loginMember, LocalDate.now(), 1L, 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESERVATION_PAST_DATETIME);
    }

    @Test
    void 미래_시간의_예약을_취소하면_성공한다() {
        Reservation reservation = new Reservation(
                1L, member, LocalDate.now().plusDays(1),
                new ReservationTime(1L, LocalTime.of(10, 0)),
                gangnamTheme(1L)
        );
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        reservationService.cancelMemberReservation(1L, loginMember);

        verify(reservationRepository).deleteById(1L);
    }

    @Test
    void 과거_시간의_예약을_취소하면_RESERVATION_EXPIRED_예외를_던진다() {
        Reservation reservation = new Reservation(
                1L, member, LocalDate.now().minusDays(1),
                new ReservationTime(1L, LocalTime.of(10, 0)),
                gangnamTheme(1L)
        );
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.cancelMemberReservation(1L, loginMember))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESERVATION_EXPIRED);

        verify(reservationRepository, never()).deleteById(any());
    }

    @Test
    void 존재하지_않는_예약을_취소하면_RESERVATION_NOT_FOUND_예외를_던진다() {
        when(reservationRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.cancelMemberReservation(1L, loginMember))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESERVATION_NOT_FOUND);

        verify(reservationRepository, never()).deleteById(any());
    }

    @Test
    void 본인이_아닌_예약을_취소하면_RESERVATION_FORBIDDEN_예외를_던진다() {
        Reservation reservation = new Reservation(
                1L, member, LocalDate.now().plusDays(1),
                new ReservationTime(1L, LocalTime.of(10, 0)),
                gangnamTheme(1L)
        );
        when(reservationRepository.findById(any())).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.cancelMemberReservation(1L, otherMember))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESERVATION_FORBIDDEN);

        verify(reservationRepository, never()).deleteById(any());
    }

    @Test
    void 본인의_미래_예약의_날짜와_시간을_변경한다() {
        ReservationTime oldTime = new ReservationTime(1L, LocalTime.of(10, 0));
        ReservationTime newTime = new ReservationTime(2L, LocalTime.of(13, 0));
        Theme theme = gangnamTheme(1L);
        Reservation reservation = new Reservation(
                1L, member, LocalDate.now().plusDays(1), oldTime, theme);
        Reservation updatedReservation = new Reservation(
                1L, member, LocalDate.now().plusDays(2), newTime, theme);

        when(reservationRepository.findById(any())).thenReturn(Optional.of(reservation));
        when(reservationTimeRepository.findById(any())).thenReturn(Optional.of(newTime));
        when(reservationRepository.existsByDateAndTimeIdAndThemeId(any(), any(), any())).thenReturn(false);
        when(reservationRepository.findById(any())).thenReturn(Optional.of(updatedReservation));

        Reservation result = reservationService.updateMemberReservation(
                1L, loginMember, LocalDate.now().plusDays(2), 2L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getDate()).isEqualTo(LocalDate.now().plusDays(2));
        assertThat(result.getTime().getId()).isEqualTo(newTime.getId());
        assertThat(result.getTime().getStartAt()).isEqualTo(newTime.getStartAt());
    }

    @Test
    void 존재하지_않는_예약을_변경하면_RESERVATION_NOT_FOUND를_던지고_수정하지_않는다() {
        when(reservationRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.updateMemberReservation(
                1L, loginMember, LocalDate.now().plusDays(1), 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESERVATION_NOT_FOUND);
    }

    @Test
    void 수정하는_예약이_본인의_예약이_아니라면_RESERVATION_FORBIDDEN을_던지고_수정하지_않는다() {
        ReservationTime time = new ReservationTime(1L, LocalTime.of(10, 0));
        Theme theme = gangnamTheme(1L);
        Reservation reservation = new Reservation(
                1L, member, LocalDate.now().plusDays(1), time, theme);
        when(reservationRepository.findById(any())).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.updateMemberReservation(
                1L, otherMember, LocalDate.now().plusDays(1), 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESERVATION_FORBIDDEN);
    }

    @Test
    void 수정하는_예약이_지난_시간의_예약이라면_RESERVATION_EXPIRED를_던지고_수정하지_않는다() {
        ReservationTime time = new ReservationTime(1L, LocalTime.of(10, 0));
        Theme theme = gangnamTheme(1L);
        Reservation reservation = new Reservation(
                1L, member, LocalDate.now().minusDays(1), time, theme);
        when(reservationRepository.findById(any())).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.updateMemberReservation(
                1L, loginMember, LocalDate.now().plusDays(1), 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESERVATION_EXPIRED);
    }

    @Test
    void 존재하지_않는_시간으로_예약_변경을_시도하면_RESERVATION_TIME_NOT_FOUND를_던지고_수정하지_않는다() {
        ReservationTime time = new ReservationTime(1L, LocalTime.of(10, 0));
        Theme theme = gangnamTheme(1L);
        Reservation reservation = new Reservation(
                1L, member, LocalDate.now().plusDays(1), time, theme);
        when(reservationRepository.findById(any())).thenReturn(Optional.of(reservation));
        when(reservationTimeRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.updateMemberReservation(
                1L, loginMember, LocalDate.now(), 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESERVATION_TIME_NOT_FOUND);
    }

    @Test
    void 과거_시간을_예약_변경을_시도한다면_RESERVATION_PAST_DATETIME을_던지고_수정하지_않는다() {
        ReservationTime time = new ReservationTime(1L, LocalTime.of(10, 0));
        Theme theme = gangnamTheme(1L);
        Reservation reservation = new Reservation(
                1L, member, LocalDate.now().plusDays(1), time, theme);
        when(reservationRepository.findById(any())).thenReturn(Optional.of(reservation));
        when(reservationTimeRepository.findById(any())).thenReturn(Optional.of(time));

        assertThatThrownBy(() -> reservationService.updateMemberReservation(
                1L, loginMember, LocalDate.now().minusDays(1), 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESERVATION_PAST_DATETIME);
    }

    @Test
    void 변경하려는_일시에_다른_예약이_있다면_RESERVATION_DUPLICATE를_던지고_수정하지_않는다() {
        ReservationTime time = new ReservationTime(1L, LocalTime.of(10, 0));
        Theme theme = gangnamTheme(1L);
        Reservation reservation = new Reservation(
                1L, member, LocalDate.now().plusDays(1), time, theme);
        when(reservationRepository.findById(any())).thenReturn(Optional.of(reservation));
        when(reservationTimeRepository.findById(any())).thenReturn(Optional.of(time));
        when(reservationRepository.existsByDateAndTimeIdAndThemeId(any(), any(), any())).thenReturn(true);

        assertThatThrownBy(() -> reservationService.updateMemberReservation(
                1L, loginMember, LocalDate.now().plusDays(1), 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESERVATION_DUPLICATE);
    }
}
