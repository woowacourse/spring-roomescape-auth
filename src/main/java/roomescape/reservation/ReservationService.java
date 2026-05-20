package roomescape.reservation;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import roomescape.exception.ErrorReason;
import roomescape.exception.RoomescapeException;
import roomescape.member.Member;
import roomescape.reservation.dto.ReservationRequest;
import roomescape.reservation.dto.ReservationResponse;
import roomescape.reservation.dto.ReservationUpdateRequest;
import roomescape.reservation.repository.ReservationRepository;
import roomescape.theme.Theme;
import roomescape.theme.repository.ThemeRepository;
import roomescape.time.ReservationTime;
import roomescape.time.repository.ReservationTimeRepository;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationTimeRepository reservationTimeRepository;
    private final ThemeRepository themeRepository;
    private final Clock clock;

    public ReservationService(ReservationRepository reservationRepository,
                              ReservationTimeRepository reservationTimeRepository,
                              ThemeRepository themeRepository,
                              Clock clock) {
        this.reservationRepository = reservationRepository;
        this.reservationTimeRepository = reservationTimeRepository;
        this.themeRepository = themeRepository;
        this.clock = clock;
    }

    @Transactional
    public ReservationResponse create(ReservationRequest request, Member member) {
        ReservationTime reservationTime = getReservationTime(request.timeId());
        Theme theme = getTheme(request.themeId());

        Reservation reservation = new Reservation(
                member,
                theme,
                request.date(),
                reservationTime,
                LocalDateTime.now(clock)
        );
        if (reservationRepository.existsActiveByDateAndThemeAndTime(request.date(), theme.getId(),
                reservationTime.getId())) {
            throw new RoomescapeException(ErrorReason.RESERVATION_DUPLICATE);
        }
        return saveAndRespond(reservation);
    }

    public List<ReservationResponse> read() {
        return reservationRepository.findAll().stream()
                .map(ReservationResponse::from)
                .toList();
    }

    public List<ReservationResponse> readByMember(Member member) {
        return reservationRepository.findByMemberId(member.getId()).stream()
                .map(ReservationResponse::from)
                .toList();
    }

    @Transactional
    public ReservationResponse update(Long id, ReservationUpdateRequest request, Member member) {
        Reservation reservation = getReservation(id);
        reservation.checkOwner(member.getId());

        ReservationTime reservationTime = getReservationTime(request.timeId());
        Theme theme = getTheme(request.themeId());

        if (reservationRepository.existsActiveByDateAndThemeAndTimeExcludingId(request.date(),
                theme.getId(),
                reservationTime.getId(), id)) {
            throw new RoomescapeException(ErrorReason.RESERVATION_DUPLICATE);
        }

        return changeAndRespond(request, reservation, theme, reservationTime);
    }

    @Transactional
    public void delete(Long id, Member member) {
        Reservation reservation = getReservation(id);
        reservation.checkOwner(member.getId());
        Reservation canceled = reservation.cancel(LocalDateTime.now(clock));
        reservationRepository.update(canceled);
    }

    private ReservationResponse saveAndRespond(Reservation reservation) {
        try {
            Reservation saved = reservationRepository.save(reservation);
            return ReservationResponse.from(saved);
        } catch (DataIntegrityViolationException e) {
            throw new RoomescapeException(ErrorReason.RESERVATION_DUPLICATE);
        }
    }

    private ReservationResponse changeAndRespond(ReservationUpdateRequest request,
                                                 Reservation reservation, Theme theme,
                                                 ReservationTime reservationTime) {
        try {
            Reservation updated = reservation.change(theme, request.date(), reservationTime,
                    LocalDateTime.now(clock));
            reservationRepository.update(updated);
            return ReservationResponse.from(updated);
        } catch (DataIntegrityViolationException e) {
            throw new RoomescapeException(ErrorReason.RESERVATION_DUPLICATE);
        }
    }

    private Reservation getReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new RoomescapeException(ErrorReason.RESERVATION_NOT_FOUND));
    }

    private Theme getTheme(Long themeId) {
        return themeRepository.findById(themeId).stream().findFirst()
                .orElseThrow(() -> new RoomescapeException(ErrorReason.THEME_NOT_FOUND));
    }

    private ReservationTime getReservationTime(Long timeId) {
        return reservationTimeRepository.findById(timeId)
                .orElseThrow(() -> new RoomescapeException(ErrorReason.RESERVATION_TIME_NOT_FOUND));
    }
}
