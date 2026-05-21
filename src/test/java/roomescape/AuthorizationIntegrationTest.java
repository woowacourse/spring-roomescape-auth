package roomescape;

import static org.assertj.core.api.Assertions.assertThat;
import static roomescape.AuthTestSupport.IQ_EMAIL;
import static roomescape.AuthTestSupport.IQ_PASSWORD;
import static roomescape.AuthTestSupport.loginAndGetCookie;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import roomescape.domain.Member;
import roomescape.domain.Reservation;
import roomescape.domain.ReservationTime;
import roomescape.domain.Theme;
import roomescape.repository.MemberRepository;
import roomescape.repository.ReservationRepository;
import roomescape.repository.ReservationTimeRepository;
import roomescape.repository.ThemeRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class AuthorizationIntegrationTest {

    private static final String FUTURE_DATE = LocalDate.now().plusDays(1)
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    private static final String FUTURE_DATE2 = LocalDate.now().plusDays(2)
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

    @LocalServerPort
    private int port;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private ReservationTimeRepository reservationTimeRepository;

    @Autowired
    private ThemeRepository themeRepository;

    @Autowired
    private MemberRepository memberRepository;

    private Member iq;
    private Member brown;
    private ReservationTime time;
    private Theme gangnamTheme;
    private Theme hongdaeTheme;
    private Reservation gangnamReservation;
    private Reservation hongdaeReservation;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        iq = memberRepository.findByEmail(IQ_EMAIL).orElseThrow();
        brown = memberRepository.findByEmail("brown@roomescape.com").orElseThrow();

        time = reservationTimeRepository.save(ReservationTime.of("10:00"));
        gangnamTheme = themeRepository.save(
                Theme.of(DomainTestFactory.GANGNAM_STORE, "강남 공포", "desc", "url"));
        hongdaeTheme = themeRepository.save(
                Theme.of(DomainTestFactory.HONGDAE_STORE, "홍대 추리", "desc", "url"));

        gangnamReservation = reservationRepository.save(
                Reservation.of(iq, FUTURE_DATE, time, gangnamTheme));
        hongdaeReservation = reservationRepository.save(
                Reservation.of(brown, FUTURE_DATE2, time, hongdaeTheme));
    }

    @Test
    void 매니저는_자기_매장의_예약만_조회할_수_있다() {
        String sessionId = loginAndGetCookie("gangnam@roomescape.com", "gangnam123");

        List<Map<String, Object>> result = RestAssured.given().log().all()
                .cookie("JSESSIONID", sessionId)
                .when().get("/reservations/managed")
                .then().log().all()
                .statusCode(200)
                .extract().jsonPath().getList(".");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).get("id")).isEqualTo((int) gangnamReservation.getId());
    }

    @Test
    void 어드민은_모든_매장의_예약을_조회할_수_있다() {
        String sessionId = loginAndGetCookie("admin@roomescape.com", "admin123");

        List<Map<String, Object>> result = RestAssured.given().log().all()
                .cookie("JSESSIONID", sessionId)
                .when().get("/reservations/managed")
                .then().log().all()
                .statusCode(200)
                .extract().jsonPath().getList(".");

        assertThat(result).hasSize(2);
    }

    @Test
    void 매니저는_자기_매장의_예약을_삭제할_수_있다() {
        String sessionId = loginAndGetCookie("gangnam@roomescape.com", "gangnam123");

        RestAssured.given().log().all()
                .cookie("JSESSIONID", sessionId)
                .when().delete("/reservations/" + gangnamReservation.getId())
                .then().log().all()
                .statusCode(204);

        assertThat(reservationRepository.findById(gangnamReservation.getId())).isEmpty();
    }

    @Test
    void 매니저가_다른_매장의_예약을_삭제하려_하면_403() {
        String sessionId = loginAndGetCookie("gangnam@roomescape.com", "gangnam123");

        Map<String, Object> response = RestAssured.given().log().all()
                .cookie("JSESSIONID", sessionId)
                .when().delete("/reservations/" + hongdaeReservation.getId())
                .then().log().all()
                .statusCode(403)
                .extract().jsonPath().getMap(".");

        assertThat(response.get("message")).isEqualTo("해당 예약을 관리할 권한이 없습니다.");
        assertThat(reservationRepository.findById(hongdaeReservation.getId())).isPresent();
    }

    @Test
    void 매니저가_다른_매장의_예약을_변경하려_하면_403() {
        String sessionId = loginAndGetCookie("gangnam@roomescape.com", "gangnam123");
        Map<String, Object> body = Map.of("date", FUTURE_DATE, "timeId", time.getId());

        Map<String, Object> response = RestAssured.given().log().all()
                .cookie("JSESSIONID", sessionId)
                .contentType(ContentType.JSON)
                .body(body)
                .when().patch("/reservations/" + hongdaeReservation.getId())
                .then().log().all()
                .statusCode(403)
                .extract().jsonPath().getMap(".");

        assertThat(response.get("message")).isEqualTo("해당 예약을 관리할 권한이 없습니다.");
    }

    @Test
    void 일반_사용자가_다른_사람의_예약을_삭제하려_하면_403() {
        String sessionId = loginAndGetCookie(IQ_EMAIL, IQ_PASSWORD);

        Map<String, Object> response = RestAssured.given().log().all()
                .cookie("JSESSIONID", sessionId)
                .when().delete("/reservations/" + hongdaeReservation.getId())
                .then().log().all()
                .statusCode(403)
                .extract().jsonPath().getMap(".");

        assertThat(response.get("message")).isEqualTo("해당 예약을 관리할 권한이 없습니다.");
    }

    @Test
    void 일반_사용자는_본인_예약을_삭제할_수_있다() {
        String sessionId = loginAndGetCookie(IQ_EMAIL, IQ_PASSWORD);

        RestAssured.given().log().all()
                .cookie("JSESSIONID", sessionId)
                .when().delete("/reservations/" + gangnamReservation.getId())
                .then().log().all()
                .statusCode(204);
    }

    @Test
    void 인증_실패와_인가_실패는_구분된다() {
        Map<String, Object> auth = RestAssured.given().log().all()
                .when().delete("/reservations/" + gangnamReservation.getId())
                .then().log().all()
                .statusCode(401)
                .extract().jsonPath().getMap(".");
        assertThat(auth.get("message")).isEqualTo("로그인이 필요합니다.");

        String sessionId = loginAndGetCookie("gangnam@roomescape.com", "gangnam123");
        Map<String, Object> forbidden = RestAssured.given().log().all()
                .cookie("JSESSIONID", sessionId)
                .when().delete("/reservations/" + hongdaeReservation.getId())
                .then().log().all()
                .statusCode(403)
                .extract().jsonPath().getMap(".");
        assertThat(forbidden.get("message")).isEqualTo("해당 예약을 관리할 권한이 없습니다.");
    }
}
