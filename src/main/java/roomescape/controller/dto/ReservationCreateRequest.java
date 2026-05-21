package roomescape.controller.dto;

public class ReservationCreateRequest {
    private String date;
    private Long timeId;
    private Long themeId;

    public ReservationCreateRequest() {
    }

    public ReservationCreateRequest(String date, Long timeId, Long themeId) {
        this.date = date;
        this.timeId = timeId;
        this.themeId = themeId;
    }

    public String getDate() {
        return date;
    }

    public Long getTimeId() {
        return timeId;
    }

    public Long getThemeId() {
        return themeId;
    }
}
