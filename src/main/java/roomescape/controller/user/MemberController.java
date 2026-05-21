package roomescape.controller.user;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import roomescape.common.resolver.LoginMember;
import roomescape.domain.Member;
import roomescape.dto.request.MemberRoleUpdateDto;
import roomescape.dto.request.ReservationRequestDto;
import roomescape.dto.response.MemberResponseDto;
import roomescape.dto.response.ReservationResponseDto;
import roomescape.service.AuthService;
import roomescape.service.ReservationService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/members")
public class MemberController {

    private final AuthService authService;
    private final ReservationService reservationService;

    public MemberController(AuthService authService, ReservationService reservationService) {
        this.authService = authService;
        this.reservationService = reservationService;
    }

    @GetMapping
    public ResponseEntity<List<MemberResponseDto>> findAll(@LoginMember Member member) {
        return ResponseEntity.ok(authService.findAll(member));
    }

    @PatchMapping("/{id}/role")
    public ResponseEntity<Void> updateRole(@PathVariable Long id,
                                           @Valid @RequestBody MemberRoleUpdateDto request) {
        authService.updateRole(id, request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{memberId}/reservations")
    public ResponseEntity<ReservationResponseDto> createReservationForMember(
            @LoginMember Member admin,
            @PathVariable Long memberId,
            @Valid @RequestBody ReservationRequestDto request) {
        ReservationResponseDto created = reservationService.createForMember(admin, memberId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .replacePath("/reservations/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}
