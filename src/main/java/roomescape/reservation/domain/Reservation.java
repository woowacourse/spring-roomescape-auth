package roomescape.reservation.domain;

import roomescape.global.exception.BusinessException;
import roomescape.global.exception.ErrorCode;
import roomescape.member.domain.Member;
import roomescape.theme.domain.Theme;
import roomescape.time.domain.ReservationTime;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public class Reservation {

    private Long id;
    private Member member;
    private LocalDate date;
    private ReservationTime time;
    private Theme theme;

    public Reservation(Long id, Member member, LocalDate date, ReservationTime time, Theme theme) {
        validateMember(member);
        validateReservationDate(date);
        validateReservationTime(time);
        validateTheme(theme);

        this.id = id;
        this.member = member;
        this.date = date;
        this.time = time;
        this.theme = theme;
    }

    public Long getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public LocalDate getDate() {
        return date;
    }

    public ReservationTime getTime() {
        return time;
    }

    public Theme getTheme() {
        return theme;
    }

    public void validateOwnedBy(Long memberId) {
        if (!this.member.getId().equals(memberId)) {
            throw new BusinessException(ErrorCode.RESERVATION_FORBIDDEN);
        }
    }

    public void validateManagedBy(Long managerStoreId) {
        if (managerStoreId == null || !this.theme.getStoreId().equals(managerStoreId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
    }

    public Long getStoreId() {
        return this.theme.getStoreId();
    }

    public void validateNotExpired(LocalDateTime dateTime) {
        if (LocalDateTime.of(date, time.getStartAt()).isBefore(dateTime)) {
            throw new BusinessException(ErrorCode.RESERVATION_EXPIRED);
        }
    }

    private void validateTheme(Theme theme) {
        if (theme == null) {
            throw new IllegalArgumentException("예약 테마는 비어있을 수 없습니다.");
        }
    }

    private void validateReservationTime(ReservationTime time) {
        if (time == null) {
            throw new IllegalArgumentException("예약 시간은 비어있을 수 없습니다.");
        }
    }

    private void validateReservationDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("예약 날짜는 비어있을 수 없습니다.");
        }
    }

    private static void validateMember(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("예약자는 비어있을 수 없습니다.");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Reservation that = (Reservation) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
