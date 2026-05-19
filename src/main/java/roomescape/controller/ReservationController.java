package roomescape.controller;

import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import roomescape.domain.Reservation;
import roomescape.domain.User;
import roomescape.dto.reservation.CreateReservationRequest;
import roomescape.dto.reservation.ReservationResponse;
import roomescape.dto.reservation.ReservationResponses;
import roomescape.dto.reservation.UpdateReservationRequest;
import roomescape.infrastructure.LoginUser;
import roomescape.service.ReservationService;

@RestController
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/mine")
    public ResponseEntity<ReservationResponses> readMyReservations(@LoginUser User user) {
        return ResponseEntity.ok(reservationService.getMyReservations(user.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> readReservationById(@PathVariable Long id) {
        return ResponseEntity.ok(ReservationResponse.from(reservationService.getReservation(id)));
    }

    @PostMapping
    public ResponseEntity<Void> createReservation(
            @LoginUser User user,
            @Valid @RequestBody CreateReservationRequest createReservationRequest) {
        Reservation createdReservation = reservationService.createReservation(user, createReservationRequest);

        URI location = URI.create("/reservations/" + createdReservation.getId());
        return ResponseEntity.created(location).build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservationResponse> updateReservation(
            @PathVariable Long id,
            @LoginUser User user,
            @Valid @RequestBody UpdateReservationRequest request) {
        Reservation updated = reservationService.updateOwnReservation(id, user.getId(), request);
        return ResponseEntity.ok(ReservationResponse.from(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelReservation(
            @PathVariable Long id,
            @LoginUser User user) {
        reservationService.cancelOwnReservation(id, user.getId());
        return ResponseEntity.ok().build();
    }
}
