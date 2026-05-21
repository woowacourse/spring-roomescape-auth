package roomescape.reservation.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import roomescape.auth.LoginMember;
import roomescape.auth.dto.LoginMemberInfo;
import roomescape.member.domain.Member;
import roomescape.reservation.domain.Reservation;
import roomescape.reservation.dto.ReservationCreateRequest;
import roomescape.reservation.dto.ReservationResponse;
import roomescape.reservation.dto.ReservationUpdateRequest;
import roomescape.reservation.service.ReservationService;

import java.util.List;

@RestController
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody ReservationCreateRequest request,
            @LoginMember LoginMemberInfo loginMember) {
        Reservation reservation = reservationService.createReservation(
                loginMember, request.date(), request.timeId(), request.themeId());
        ReservationResponse response = ReservationResponse.from(reservation);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ReservationResponse>> getMemberReservations(
            @LoginMember LoginMemberInfo loginMember) {
        List<Reservation> userReservation = reservationService.getMemberReservations(loginMember);
        List<ReservationResponse> response = userReservation.stream()
                .map(ReservationResponse::from)
                .toList();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelMemberReservation(
            @PathVariable("id") Long id,
            @LoginMember LoginMemberInfo loginMember) {
        reservationService.cancelMemberReservation(id, loginMember);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ReservationResponse> updateMemberReservation(
            @PathVariable("id") Long id,
            @Valid @RequestBody ReservationUpdateRequest request,
            @LoginMember LoginMemberInfo loginMember) {
        Reservation reservation = reservationService.updateMemberReservation(
                id, loginMember, request.date(), request.timeId()
        );
        ReservationResponse response = ReservationResponse.from(reservation);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
