package roomescape.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import roomescape.auth.AuthRequired;
import roomescape.auth.LoginMember;
import roomescape.controller.dto.ReservationCreateRequest;
import roomescape.controller.dto.ReservationResponse;
import roomescape.controller.dto.ReservationUpdateRequest;
import roomescape.domain.Member;
import roomescape.domain.Reservation;
import roomescape.service.ReservationService;

@RestController
@RequestMapping("/reservations")
public class ReservationController {
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping
    public List<ReservationResponse> findAll() {
        return reservationService.findAll().stream()
                .map(ReservationResponse::toDto)
                .toList();
    }

    @GetMapping("/mine")
    @AuthRequired
    public List<ReservationResponse> findMine(@LoginMember Member member) {
        return reservationService.findByMember(member).stream()
                .map(ReservationResponse::toDto)
                .toList();
    }

    @GetMapping("/managed")
    @AuthRequired
    public List<ReservationResponse> findManaged(@LoginMember Member member) {
        return reservationService.findVisibleTo(member).stream()
                .map(ReservationResponse::toDto)
                .toList();
    }

    @PostMapping
    @AuthRequired
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse create(@LoginMember Member member,
            @RequestBody ReservationCreateRequest dto) {
        Reservation reservation = reservationService.reserve(member, dto);
        return ReservationResponse.toDto(reservation);
    }

    @PatchMapping("/{id}")
    @AuthRequired
    @ResponseStatus(HttpStatus.OK)
    public ReservationResponse update(@LoginMember Member member,
            @PathVariable Long id, @RequestBody ReservationUpdateRequest dto) {
        Reservation reservation = reservationService.update(member, id, dto);
        return ReservationResponse.toDto(reservation);
    }

    @DeleteMapping("/{id}")
    @AuthRequired
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@LoginMember Member member, @PathVariable Long id) {
        reservationService.cancel(member, id);
    }
}
