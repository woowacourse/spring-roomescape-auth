package roomescape.controller.dto;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AdminReservationRequestTest {

    private static final Long VALID_MEMBER_ID = 1L;
    private static final LocalDate VALID_DATE = LocalDate.of(2026, 5, 9);
    private static final Long VALID_TIME_ID = 1L;
    private static final Long VALID_THEME_ID = 1L;

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    @DisplayName("모든 값이 유효하면 위반이 없다")
    void 모든_값이_유효하면_위반이_없다() {
        AdminReservationRequest request = new AdminReservationRequest(
                VALID_MEMBER_ID, VALID_DATE, VALID_TIME_ID, VALID_THEME_ID);

        Set<ConstraintViolation<AdminReservationRequest>> violations = validator.validate(request);

        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("회원 ID가 null이면 위반이 발생한다")
    void 회원_ID가_null이면_위반이_발생한다() {
        AdminReservationRequest request = new AdminReservationRequest(
                null, VALID_DATE, VALID_TIME_ID, VALID_THEME_ID);

        Set<ConstraintViolation<AdminReservationRequest>> violations = validator.validate(request);

        assertThat(violations).extracting(ConstraintViolation::getMessage)
                .contains("회원 ID는 필수입니다");
    }

    @Test
    @DisplayName("회원 ID가 0이면 위반이 발생한다")
    void 회원_ID가_0이면_위반이_발생한다() {
        AdminReservationRequest request = new AdminReservationRequest(
                0L, VALID_DATE, VALID_TIME_ID, VALID_THEME_ID);

        Set<ConstraintViolation<AdminReservationRequest>> violations = validator.validate(request);

        assertThat(violations).extracting(ConstraintViolation::getMessage)
                .contains("회원 ID는 1 이상이여야 합니다");
    }

    @Test
    @DisplayName("날짜가 null이면 위반이 발생한다")
    void 날짜가_null이면_위반이_발생한다() {
        AdminReservationRequest request = new AdminReservationRequest(
                VALID_MEMBER_ID, null, VALID_TIME_ID, VALID_THEME_ID);

        Set<ConstraintViolation<AdminReservationRequest>> violations = validator.validate(request);

        assertThat(violations).extracting(ConstraintViolation::getMessage)
                .contains("예약 날짜는 필수입니다");
    }

    @Test
    @DisplayName("시간 ID가 null이면 위반이 발생한다")
    void 시간_ID가_null이면_위반이_발생한다() {
        AdminReservationRequest request = new AdminReservationRequest(
                VALID_MEMBER_ID, VALID_DATE, null, VALID_THEME_ID);

        Set<ConstraintViolation<AdminReservationRequest>> violations = validator.validate(request);

        assertThat(violations).extracting(ConstraintViolation::getMessage)
                .contains("시간 ID는 필수입니다");
    }

    @Test
    @DisplayName("시간 ID가 0이면 위반이 발생한다")
    void 시간_ID가_0이면_위반이_발생한다() {
        AdminReservationRequest request = new AdminReservationRequest(
                VALID_MEMBER_ID, VALID_DATE, 0L, VALID_THEME_ID);

        Set<ConstraintViolation<AdminReservationRequest>> violations = validator.validate(request);

        assertThat(violations).extracting(ConstraintViolation::getMessage)
                .contains("시간 ID는 1 이상이여야 합니다");
    }

    @Test
    @DisplayName("테마 ID가 null이면 위반이 발생한다")
    void 테마_ID가_null이면_위반이_발생한다() {
        AdminReservationRequest request = new AdminReservationRequest(
                VALID_MEMBER_ID, VALID_DATE, VALID_TIME_ID, null);

        Set<ConstraintViolation<AdminReservationRequest>> violations = validator.validate(request);

        assertThat(violations).extracting(ConstraintViolation::getMessage)
                .contains("테마 ID는 필수입니다");
    }

    @Test
    @DisplayName("테마 ID가 0이면 위반이 발생한다")
    void 테마_ID가_0이면_위반이_발생한다() {
        AdminReservationRequest request = new AdminReservationRequest(
                VALID_MEMBER_ID, VALID_DATE, VALID_TIME_ID, 0L);

        Set<ConstraintViolation<AdminReservationRequest>> violations = validator.validate(request);

        assertThat(violations).extracting(ConstraintViolation::getMessage)
                .contains("테마 ID는 1 이상이여야 합니다");
    }
}