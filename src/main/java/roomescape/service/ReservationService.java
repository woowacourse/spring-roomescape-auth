package roomescape.service;

import java.util.List;
import org.springframework.stereotype.Service;
import roomescape.controller.dto.ReservationCreateRequest;
import roomescape.controller.dto.ReservationUpdateRequest;
import roomescape.domain.Member;
import roomescape.domain.MemberRole;
import roomescape.domain.Reservation;
import roomescape.domain.ReservationDate;
import roomescape.domain.ReservationTime;
import roomescape.domain.Reservations;
import roomescape.domain.Theme;
import roomescape.exception.ConflictException;
import roomescape.exception.ForbiddenException;
import roomescape.exception.NotFoundException;
import roomescape.repository.ReservationRepository;

@Service
public class ReservationService {
    private static final String INVALID_RESERVATION_ID = "요청한 예약을 찾을 수 없습니다.";
    private static final String DUPLICATED_RESERVATION = "해당 날짜, 테마, 시간에 이미 중복된 예약이 존재합니다.";
    private static final String NOT_AUTHORIZED = "해당 예약을 관리할 권한이 없습니다.";

    private final ReservationRepository reservationRepository;
    private final ReservationTimeService reservationTimeService;
    private final ThemeService themeService;

    public ReservationService(ReservationRepository reservationRepository,
            ReservationTimeService reservationTimeService,
            ThemeService themeService) {
        this.reservationRepository = reservationRepository;
        this.reservationTimeService = reservationTimeService;
        this.themeService = themeService;
    }

    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    public List<Reservation> findByMember(Member member) {
        return reservationRepository.findByMemberId(member.getId());
    }

    public List<Reservation> findVisibleTo(Member member) {
        if (member.getRole() == MemberRole.ADMIN) {
            return reservationRepository.findAll();
        }
        if (member.getRole() == MemberRole.MANAGER) {
            return member.getManagedStore()
                    .map(store -> reservationRepository.findByStoreId(store.getId()))
                    .orElseGet(List::of);
        }
        return reservationRepository.findByMemberId(member.getId());
    }

    public Reservation reserve(Member member, ReservationCreateRequest request) {
        ReservationDate reservationDate = ReservationDate.from(request.getDate());
        ReservationTime reservationTime = reservationTimeService.find(request.getTimeId());
        Theme theme = themeService.find(request.getThemeId());

        reservationTime.validateReservable(reservationDate.getDate());
        validateNoDuplicate(request.getTimeId(), request.getThemeId(), reservationDate);

        Reservation reservation = Reservation.of(member, request.getDate(), reservationTime, theme);
        return reservationRepository.save(reservation);
    }

    public Reservation update(Member actor, long reservationId, ReservationUpdateRequest request) {
        Reservation existing = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new NotFoundException(INVALID_RESERVATION_ID));
        ensureManageable(actor, existing);

        ReservationDate newDate = ReservationDate.from(request.getDate());
        ReservationTime newTime = reservationTimeService.find(request.getTimeId());

        newTime.validateReservable(newDate.getDate());
        validateNoDuplicateForUpdate(reservationId, request.getTimeId(), existing.getTheme().getId(), newDate);

        reservationRepository.update(reservationId, newDate.getDate(), request.getTimeId());

        return Reservation.of(reservationId, existing.getMember(), newDate, newTime, existing.getTheme());
    }

    public void cancel(Member actor, long reservationId) {
        Reservation existing = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new NotFoundException(INVALID_RESERVATION_ID));
        ensureManageable(actor, existing);
        reservationRepository.deleteById(reservationId);
    }

    private void ensureManageable(Member actor, Reservation reservation) {
        if (!actor.canManage(reservation)) {
            throw new ForbiddenException(NOT_AUTHORIZED);
        }
    }

    private void validateNoDuplicate(Long timeId, Long themeId, ReservationDate reservationDate) {
        Reservations reservations = new Reservations(
                reservationRepository.findByTimeAndTheme(timeId, themeId));
        if (reservations.hasReservationOn(reservationDate)) {
            throw new ConflictException(DUPLICATED_RESERVATION);
        }
    }

    private void validateNoDuplicateForUpdate(long excludeId, Long timeId, Long themeId,
            ReservationDate reservationDate) {
        Reservations reservations = new Reservations(
                reservationRepository.findByTimeAndTheme(timeId, themeId));
        if (reservations.hasReservationOnExcluding(reservationDate, excludeId)) {
            throw new ConflictException(DUPLICATED_RESERVATION);
        }
    }
}
