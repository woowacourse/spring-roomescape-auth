package roomescape;

import static org.hamcrest.Matchers.is;
import static roomescape.AuthTestSupport.IQ_EMAIL;
import static roomescape.AuthTestSupport.IQ_PASSWORD;
import static roomescape.AuthTestSupport.loginAndGetCookie;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import roomescape.domain.ReservationTime;
import roomescape.domain.Theme;
import roomescape.repository.ReservationTimeRepository;
import roomescape.repository.ThemeRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class ReservationAndTimeIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private ReservationTimeRepository reservationTimeRepository;

    @Autowired
    private ThemeRepository themeRepository;

    private ReservationTime savedTime;
    private Theme savedTheme;

    @BeforeEach
    void init() {
        RestAssured.port = port;
        LocalTime futureTime = LocalTime.now().plusHours(1).withSecond(0).withNano(0);
        savedTime = reservationTimeRepository.save(
                ReservationTime.of(futureTime.format(DateTimeFormatter.ofPattern("HH:mm"))));
        savedTheme = themeRepository.save(Theme.of(roomescape.DomainTestFactory.DEFAULT_STORE, "공포", "무서워요", "https://zeze.com"));
    }

    @Test
    void 예약_조회() {
        RestAssured.given().log().all()
                .when().get("/reservations")
                .then().log().all()
                .statusCode(200)
                .body("size()", is(0));
    }

    @Test
    void 예약_추가_및_삭제() {
        String futureDate = LocalDate.now().plusDays(1)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        Map<String, Object> params = new HashMap<>();
        params.put("date", futureDate);
        params.put("timeId", savedTime.getId());
        params.put("themeId", savedTheme.getId());

        String sessionId = loginAndGetCookie(IQ_EMAIL, IQ_PASSWORD);

        int createdId = RestAssured.given().log().all()
                .cookie("JSESSIONID", sessionId)
                .contentType(ContentType.JSON)
                .body(params)
                .when().post("/reservations")
                .then().log().all()
                .statusCode(201)
                .extract().path("id");

        RestAssured.given().log().all()
                .when().get("/reservations")
                .then().log().all()
                .statusCode(200)
                .body("size()", is(1));

        RestAssured.given().log().all()
                .cookie("JSESSIONID", sessionId)
                .when().delete("/reservations/" + createdId)
                .then().log().all()
                .statusCode(204);

        RestAssured.given().log().all()
                .when().get("/reservations")
                .then().log().all()
                .statusCode(200)
                .body("size()", is(0));
    }
}
