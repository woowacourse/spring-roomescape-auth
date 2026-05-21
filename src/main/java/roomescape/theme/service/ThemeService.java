package roomescape.theme.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import roomescape.auth.dto.LoginMemberInfo;
import roomescape.global.exception.BusinessException;
import roomescape.global.exception.ErrorCode;
import roomescape.reservation.repository.ReservationRepository;
import roomescape.store.domain.Store;
import roomescape.store.repository.StoreRepository;
import roomescape.theme.domain.Theme;
import roomescape.theme.repository.ThemeRepository;
import roomescape.time.domain.ReservationTime;
import roomescape.time.repository.ReservationTimeRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ThemeService {

    private final ThemeRepository themeRepository;
    private final ReservationTimeRepository reservationTimeRepository;
    private final ReservationRepository reservationRepository;
    private final StoreRepository storeRepository;

    public ThemeService(ThemeRepository themeRepository,
                        ReservationTimeRepository reservationTimeRepository,
                        ReservationRepository reservationRepository,
                        StoreRepository storeRepository) {
        this.themeRepository = themeRepository;
        this.reservationTimeRepository = reservationTimeRepository;
        this.reservationRepository = reservationRepository;
        this.storeRepository = storeRepository;
    }

    @Transactional
    public Theme createTheme(LoginMemberInfo manager, String name, String description, String thumbnail) {
        Store store = storeRepository.findById(manager.storeId())
                .orElseThrow(() -> new BusinessException(ErrorCode.FORBIDDEN));
        Theme theme = new Theme(null, name, description, thumbnail, store);
        return themeRepository.save(theme);
    }

    @Transactional
    public void removeTheme(LoginMemberInfo manager, Long id) {
        Theme theme = themeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.THEME_NOT_FOUND));
        if (!theme.getStoreId().equals(manager.storeId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        if (reservationRepository.existsByThemeId(id)) {
            throw new BusinessException(ErrorCode.THEME_IN_USE);
        }
        themeRepository.remove(id);
    }

    public List<Theme> getThemes() {
        return themeRepository.findAll();
    }

    public List<AvailableTime> getAvailableTimes(Long id, LocalDate date){
        List<ReservationTime> reservationTimes = reservationTimeRepository.findAll();
        List<Long> availableTimes = themeRepository.findNotAvailableTimes(id, date);

        LocalDateTime now = LocalDateTime.now();

        return reservationTimes.stream()
                .map(t -> {
                    boolean isExisted = availableTimes.contains(t.getId());
                    boolean isBefore = LocalDateTime.of(date, t.getStartAt()).isBefore(now);
                    return AvailableTime.of(
                            t.getId(),
                            t.getStartAt(),
                            !isExisted && !isBefore
                    );
                })
                .toList();
    }

    public List<Theme> getPopularThemes(int days, int limit) {
        LocalDate now = LocalDate.now();
        LocalDate endDate = now.minusDays(1);
        LocalDate startDate = endDate.minusDays(days);

        return themeRepository.findPopularThemes(startDate, endDate, limit);
    }
}
