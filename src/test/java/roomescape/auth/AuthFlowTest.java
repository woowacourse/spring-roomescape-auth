package roomescape.auth;

import static org.hamcrest.Matchers.notNullValue;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@Sql(scripts = {"/schema.sql", "/data.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class AuthFlowTest {

    @Test
    void 로그인_성공시_토큰_응답() {
        Map<String, String> body = new HashMap<>();
        body.put("email", "user1@test.com");
        body.put("password", "password1");

        RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post("/login")
                .then().log().all()
                .statusCode(200)
                .body("accessToken", notNullValue());
    }

    @Test
    void 잘못된_비밀번호로_로그인시_401() {
        Map<String, String> body = new HashMap<>();
        body.put("email", "user1@test.com");
        body.put("password", "wrong-password");

        RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post("/login")
                .then().log().all()
                .statusCode(401);
    }

    @Test
    void 인증_없이_예약_생성시_401() {
        Map<String, Object> reservation = new HashMap<>();
        reservation.put("themeId", 1);
        reservation.put("date", "2026-12-31");
        reservation.put("timeId", 1);

        RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(reservation)
                .when().post("/api/reservations")
                .then().log().all()
                .statusCode(401);
    }

    @Test
    void 잘못된_토큰으로_예약_생성시_401() {
        Map<String, Object> reservation = new HashMap<>();
        reservation.put("themeId", 1);
        reservation.put("date", "2026-12-31");
        reservation.put("timeId", 1);

        RestAssured.given().log().all()
                .header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token")
                .contentType(ContentType.JSON)
                .body(reservation)
                .when().post("/api/reservations")
                .then().log().all()
                .statusCode(401);
    }
}
