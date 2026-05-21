package roomescape.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import roomescape.common.exception.RestApiException;
import roomescape.common.exception.code.MemberErrorCode;
import roomescape.common.exception.code.ReservationErrorCode;
import roomescape.common.exception.code.StoreErrorCode;
import roomescape.common.exception.code.ThemeErrorCode;
import roomescape.common.exception.code.TimeErrorCode;
import roomescape.dao.MemberDao;
import roomescape.dao.ReservationDao;
import roomescape.dao.StoreDao;
import roomescape.dao.ThemeDao;
import roomescape.dao.TimeDao;
import roomescape.dao.row.MemberRow;
import roomescape.dao.row.ReservationRow;
import roomescape.dao.row.StoreRow;
import roomescape.dao.row.ThemeRow;
import roomescape.dao.row.TimeRow;
import roomescape.domain.Member;
import roomescape.domain.Reservation;
import roomescape.domain.Store;
import roomescape.domain.Theme;
import roomescape.domain.Time;
import roomescape.domain.vo.Name;
import roomescape.dto.request.ReservationRequestDto;
import roomescape.dto.request.ReservationUpdateDto;
import roomescape.dto.response.ReservationResponseDto;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReservationService {
    private final ReservationDao reservationDao;
    private final TimeDao timeDao;
    private final ThemeDao themeDao;
    private final StoreDao storeDao;
    private final MemberDao memberDao;
    private final Clock clock;

    public ReservationService(
            ReservationDao reservationDao,
            TimeDao timeDao,
            ThemeDao themeDao,
            StoreDao storeDao,
            MemberDao memberDao,
            Clock clock
    ) {
        this.reservationDao = reservationDao;
        this.timeDao = timeDao;
        this.themeDao = themeDao;
        this.storeDao = storeDao;
        this.memberDao = memberDao;
        this.clock = clock;
    }

    public List<ReservationResponseDto> findAll(Member member) {
        if (member.getRole().isAdmin() || member.getRole().isManager()) {
            return reservationDao.findAll().stream()
                    .map(ReservationResponseDto::from)
                    .toList();
        }
        return reservationDao.findByName(member.getName().value()).stream()
                .map(ReservationResponseDto::from)
                .toList();
    }

    public ReservationResponseDto findById(Long id) {
        return reservationDao.findById(id)
                .map(ReservationResponseDto::from)
                .orElseThrow(() -> new RestApiException(ReservationErrorCode.NOT_FOUND));
    }

    @Transactional
    public ReservationResponseDto create(Member member, ReservationRequestDto request) {
        return createReservation(member.getName().value(), request);
    }

    @Transactional
    public ReservationResponseDto createForMember(Member admin, Long targetMemberId, ReservationRequestDto request) {
        admin.requireAdmin();
        String name = memberDao.findById(targetMemberId)
                .map(MemberRow::toDomain)
                .map(m -> m.getName().value())
                .orElseThrow(() -> new RestApiException(MemberErrorCode.NOT_FOUND));
        return createReservation(name, request);
    }

    private ReservationResponseDto createReservation(String name, ReservationRequestDto request) {
        Time time = timeDao.findById(request.timeId())
                .map(TimeRow::toDomain)
                .orElseThrow(() -> new RestApiException(TimeErrorCode.NOT_FOUND));
        Theme theme = themeDao.findById(request.themeId())
                .map(ThemeRow::toDomain)
                .orElseThrow(() -> new RestApiException(ThemeErrorCode.NOT_FOUND));
        Store store = storeDao.findById(request.storeId())
                .map(StoreRow::toDomain)
                .orElseThrow(() -> new RestApiException(StoreErrorCode.NOT_FOUND));

        if (reservationDao.existsByThemeIdAndTimeIdAndStoreIdAndDate(
                request.themeId(), request.timeId(), request.storeId(), request.date())) {
            throw new RestApiException(ReservationErrorCode.DUPLICATE);
        }

        Reservation reservation = Reservation.create(
                new Name(name), request.date(), time, theme, store, LocalDateTime.now(clock));

        return ReservationResponseDto.from(reservationDao.create(ReservationRow.from(reservation)));
    }

    @Transactional
    public void delete(Long id, Member member) {
        Reservation reservation = (member.getRole().isAdmin() || member.getRole().isManager())
                ? reservationDao.findById(id)
                        .map(ReservationRow::toDomain)
                        .orElseThrow(() -> new RestApiException(ReservationErrorCode.NOT_FOUND))
                : reservationDao.findByIdAndName(id, member.getName().value())
                        .map(ReservationRow::toDomain)
                        .orElseThrow(() -> new RestApiException(ReservationErrorCode.NOT_FOUND));

        if (!reservation.isDeletable(LocalDateTime.now(clock))) {
            throw new RestApiException(ReservationErrorCode.DUPLICATE);
        }
        reservationDao.delete(id);
    }

    @Transactional
    public ReservationResponseDto update(Long id, String name, ReservationUpdateDto request) {
        Time time = timeDao.findById(request.timeId())
                .map(TimeRow::toDomain)
                .orElseThrow(() -> new RestApiException(TimeErrorCode.NOT_FOUND));
        Theme theme = themeDao.findById(request.themeId())
                .map(ThemeRow::toDomain)
                .orElseThrow(() -> new RestApiException(ThemeErrorCode.NOT_FOUND));
        Store store = storeDao.findById(request.storeId())
                .map(StoreRow::toDomain)
                .orElseThrow(() -> new RestApiException(StoreErrorCode.NOT_FOUND));

        ReservationRow existing = reservationDao.findById(id)
                .orElseThrow(() -> new RestApiException(ReservationErrorCode.NOT_FOUND));

        if (reservationDao.existsByThemeIdAndTimeIdAndStoreIdAndDateAndIdNot(
                request.themeId(), request.timeId(), request.storeId(), request.date(), id)) {
            throw new RestApiException(ReservationErrorCode.DUPLICATE);
        }

        Reservation updated = existing.toDomain()
                .update(new Name(name), request.date(), time, theme, store, LocalDateTime.now(clock));

        return ReservationResponseDto.from(reservationDao.update(ReservationRow.from(updated)));
    }
}
