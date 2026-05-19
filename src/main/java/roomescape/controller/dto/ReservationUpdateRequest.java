package roomescape.controller.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import roomescape.service.dto.ReservationUpdateCommand;

public record ReservationUpdateRequest(
        @NotNull(message = "예약 날짜는 필수입니다")
        @JsonFormat(pattern = "yyyy-MM-dd") LocalDate date,
        @NotNull(message = "시간 ID는 필수입니다")
        @Positive(message = "시간 ID는 1 이상이여야 합니다") Long timeId
) {
    public ReservationUpdateCommand toCommand(Long id, Long memberId) {
        return new ReservationUpdateCommand(id, memberId, date, timeId);
    }
}
