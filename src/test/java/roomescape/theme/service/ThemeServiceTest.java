package roomescape.theme.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import roomescape.auth.dto.LoginMemberInfo;
import roomescape.global.exception.BusinessException;
import roomescape.global.exception.ErrorCode;
import roomescape.member.domain.Role;
import roomescape.reservation.repository.ReservationRepository;
import roomescape.store.domain.Store;
import roomescape.store.repository.StoreRepository;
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
class ThemeServiceTest {

    @Mock
    private ThemeRepository themeRepository;

    @Mock
    private ReservationTimeRepository reservationTimeRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private StoreRepository storeRepository;

    @InjectMocks
    private ThemeService themeService;

    private final Store gangnam = new Store(1L, "강남점");
    private final Store hongdae = new Store(2L, "홍대점");
    private final LoginMemberInfo gangnamManager =
            new LoginMemberInfo(1L, "어셔", "asher@test.com", Role.ADMIN, 1L);
    private final LoginMemberInfo hongdaeManager =
            new LoginMemberInfo(2L, "홍대매니저", "hongdae@test.com", Role.ADMIN, 2L);

    @Test
    void 테마_목록을_조회하면_Repository_findAll_결과를_반환한다() {
        List<Theme> themes = List.of(new Theme(1L, "공포방", "무서운방입니다.", "image-url", gangnam));
        when(themeRepository.findAll()).thenReturn(themes);

        List<Theme> result = themeService.getThemes();

        verify(themeRepository, times(1)).findAll();
        assertThat(result).isSameAs(themes);
    }

    @Test
    void 테마를_생성하면_매니저의_매장에_저장한다() {
        Theme saved = new Theme(1L, "공포방", "무서운방입니다.", "image-url", gangnam);
        when(storeRepository.findById(1L)).thenReturn(Optional.of(gangnam));
        when(themeRepository.save(any(Theme.class))).thenReturn(saved);

        Theme result = themeService.createTheme(gangnamManager, "공포방", "무서운방입니다.", "image-url");

        verify(themeRepository, times(1)).save(any(Theme.class));
        assertThat(result).isSameAs(saved);
    }

    @Test
    void 자기_매장의_테마는_삭제_가능하다() {
        Theme theme = new Theme(3L, "공포방", "무서운방입니다.", "image-url", gangnam);
        when(themeRepository.findById(3L)).thenReturn(Optional.of(theme));
        when(reservationRepository.existsByThemeId(3L)).thenReturn(false);

        themeService.removeTheme(gangnamManager, 3L);

        verify(themeRepository).remove(3L);
    }

    @Test
    void 다른_매장의_테마는_삭제할_수_없고_FORBIDDEN_예외를_던진다() {
        Theme theme = new Theme(3L, "공포방", "무서운방입니다.", "image-url", gangnam);
        when(themeRepository.findById(3L)).thenReturn(Optional.of(theme));

        assertThatThrownBy(() -> themeService.removeTheme(hongdaeManager, 3L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.FORBIDDEN);

        verify(themeRepository, never()).remove(any());
    }

    @Test
    void 테마와_날짜로_예약_가능한_시간을_조회한다() {
        List<ReservationTime> reservationTimes = List.of(
                new ReservationTime(1L, LocalTime.of(13, 0)),
                new ReservationTime(2L, LocalTime.of(15, 0)),
                new ReservationTime(3L, LocalTime.of(18, 0)),
                new ReservationTime(4L, LocalTime.of(20, 0))
        );
        List<Long> availableTimes = List.of(1L, 3L);
        when(reservationTimeRepository.findAll()).thenReturn(reservationTimes);
        when(themeRepository.findNotAvailableTimes(any(), any())).thenReturn(availableTimes);

        List<AvailableTime> result = themeService.getAvailableTimes(1L, LocalDate.now().plusDays(1));

        verify(reservationTimeRepository, times(1)).findAll();
        verify(themeRepository, times(1)).findNotAvailableTimes(any(), any());
        assertThat(result.size()).isEqualTo(4);
        assertThat(result.get(0).isAvailable()).isFalse();
        assertThat(result.get(1).isAvailable()).isTrue();
        assertThat(result.get(2).isAvailable()).isFalse();
        assertThat(result.get(3).isAvailable()).isTrue();
    }

    @Test
    void 인기_테마_목록을_조회하면_Repository_findPopularThemes_결과를_반환한다() {
        List<Theme> themes = List.of(
                new Theme(1L, "공포방1", "무서워요1", "image-url1", gangnam),
                new Theme(2L, "공포방2", "무서워요2", "image-url2", gangnam),
                new Theme(3L, "공포방3", "무서워요3", "image-url3", gangnam),
                new Theme(4L, "공포방4", "무서워요4", "image-url4", gangnam),
                new Theme(5L, "공포방5", "무서워요5", "image-url5", gangnam),
                new Theme(6L, "공포방6", "무서워요6", "image-url6", gangnam),
                new Theme(7L, "공포방7", "무서워요7", "image-url7", gangnam),
                new Theme(8L, "공포방8", "무서워요8", "image-url8", gangnam),
                new Theme(9L, "공포방9", "무서워요9", "image-url9", gangnam),
                new Theme(10L, "공포방10", "무서워요10", "image-url10", gangnam)
        );

        when(themeRepository.findPopularThemes(any(), any(), anyInt())).thenReturn(themes);

        List<Theme> result = themeService.getPopularThemes(7, 10);
        verify(themeRepository, times(1)).findPopularThemes(any(), any(), anyInt());

        assertThat(result.size()).isEqualTo(10);
    }

    @Test
    void 예약이_있는_테마를_삭제하면_예외가_발생하고_삭제를_하지_않는다() {
        Theme theme = new Theme(1L, "공포방", "무서운방입니다.", "image-url", gangnam);
        when(themeRepository.findById(1L)).thenReturn(Optional.of(theme));
        when(reservationRepository.existsByThemeId(1L)).thenReturn(true);

        assertThatThrownBy(() -> themeService.removeTheme(gangnamManager, 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.THEME_IN_USE);

        verify(themeRepository, never()).remove(any());
    }
}
