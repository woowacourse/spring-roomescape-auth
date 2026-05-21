package roomescape.reservation.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import roomescape.auth.dto.LoginMemberInfo;
import roomescape.global.exception.BusinessException;
import roomescape.global.exception.ErrorCode;
import roomescape.member.domain.Member;
import roomescape.member.repository.MemberRepository;
import roomescape.reservation.domain.Reservation;
import roomescape.reservation.repository.ReservationRepository;
import roomescape.theme.domain.Theme;
import roomescape.theme.repository.ThemeRepository;
import roomescape.time.domain.ReservationTime;
import roomescape.time.repository.ReservationTimeRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationTimeRepository reservationTimeRepository;
    private final ThemeRepository themeRepository;
    private final MemberRepository memberRepository;

    public ReservationService(ReservationRepository reservationRepository, ReservationTimeRepository reservationTimeRepository, ThemeRepository themeRepository, MemberRepository memberRepository) {
        this.reservationRepository = reservationRepository;
        this.reservationTimeRepository = reservationTimeRepository;
        this.themeRepository = themeRepository;
        this.memberRepository = memberRepository;
    }

    public List<Reservation> getReservationsByManager(LoginMemberInfo manager) {
        return reservationRepository.findByManagerStoreId(manager.storeId());
    }

    @Transactional
    public Reservation createReservation(LoginMemberInfo loginMember, LocalDate date, Long timeId, Long themeId) {
        Member member = memberRepository.findById(loginMember.id())
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));
        ReservationTime time = reservationTimeRepository.findById(timeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESERVATION_TIME_NOT_FOUND));
        Theme theme = themeRepository.findById(themeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.THEME_NOT_FOUND));
        validatePastDateTime(date, time);
        if (reservationRepository.existsByDateAndTimeIdAndThemeId(date, timeId, themeId)) {
            throw new BusinessException(ErrorCode.RESERVATION_DUPLICATE);
        }
        Reservation reservation = new Reservation(null, member, date, time, theme);

        return reservationRepository.save(reservation);
    }

    @Transactional
    public void deleteReservationByManager(LoginMemberInfo manager, Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESERVATION_NOT_FOUND));
        reservation.validateManagedBy(manager.storeId());
        reservationRepository.deleteById(id);
    }

    @Transactional
    public Reservation updateReservationByManager(LoginMemberInfo manager, Long id, LocalDate date, Long timeId) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESERVATION_NOT_FOUND));
        reservation.validateManagedBy(manager.storeId());
        reservation.validateNotExpired(LocalDateTime.now());

        ReservationTime newTime = reservationTimeRepository.findById(timeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESERVATION_TIME_NOT_FOUND));
        validatePastDateTime(date, newTime);

        if (reservationRepository.existsByDateAndTimeIdAndThemeId(date, timeId, reservation.getTheme().getId())) {
            throw new BusinessException(ErrorCode.RESERVATION_DUPLICATE);
        }
        reservationRepository.update(id, date, timeId);

        return reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESERVATION_NOT_FOUND));
    }

    public List<Reservation> getMemberReservations(LoginMemberInfo loginMember) {
        return reservationRepository.findByMemberId(loginMember.id());
    }

    @Transactional
    public void cancelMemberReservation(Long id, LoginMemberInfo loginMember) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESERVATION_NOT_FOUND));
        reservation.validateOwnedBy(loginMember.id());
        reservation.validateNotExpired(LocalDateTime.now());
        reservationRepository.deleteById(id);
    }

    @Transactional
    public Reservation updateMemberReservation(Long id, LoginMemberInfo loginMember, LocalDate date, Long timeId) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESERVATION_NOT_FOUND));
        reservation.validateOwnedBy(loginMember.id());
        reservation.validateNotExpired(LocalDateTime.now());

        ReservationTime newTime = reservationTimeRepository.findById(timeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESERVATION_TIME_NOT_FOUND));
        validatePastDateTime(date, newTime);

        if (reservationRepository.existsByDateAndTimeIdAndThemeId(date, timeId, reservation.getTheme().getId())) {
            throw new BusinessException(ErrorCode.RESERVATION_DUPLICATE);
        }
        reservationRepository.update(id, date, timeId);

        return reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESERVATION_NOT_FOUND));
    }

    private void validatePastDateTime(LocalDate date, ReservationTime time) {
        LocalDateTime request = LocalDateTime.of(date, time.getStartAt());
        if (request.isBefore(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.RESERVATION_PAST_DATETIME);
        }
    }
}
