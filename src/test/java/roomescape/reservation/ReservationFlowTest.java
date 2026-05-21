package roomescape.reservation;

import static org.hamcrest.Matchers.is;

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
class ReservationFlowTest {

    @Test
    void 예약_추가시_가능_시간_제외() {
        String token = login("user1@test.com", "password1");
        int themeId = 2;
        String date = "2026-12-31";

        int sizeBefore = RestAssured.given().log().all()
                .queryParam("theme_id", themeId)
                .queryParam("date", date)
                .when().get("/api/times/availability")
                .then().log().all()
                .statusCode(200)
                .extract().jsonPath().getInt("size()");

        Map<String, Object> reservation = new HashMap<>();
        reservation.put("themeId", themeId);
        reservation.put("date", date);
        reservation.put("timeId", 1);

        RestAssured.given().log().all()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(reservation)
                .when().post("/api/reservations")
                .then().log().all()
                .statusCode(201);

        RestAssured.given().log().all()
                .queryParam("theme_id", themeId)
                .queryParam("date", date)
                .when().get("/api/times/availability")
                .then().log().all()
                .statusCode(200)
                .body("size()", is(sizeBefore - 1));
    }

    @Test
    void 중복_예약_추가시_409() {
        String token = login("user4@test.com", "password4");
        Map<String, Object> reservation = new HashMap<>();
        reservation.put("themeId", 1);
        reservation.put("date", "2026-12-30");
        reservation.put("timeId", 1);

        RestAssured.given().log().all()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(reservation)
                .when().post("/api/reservations")
                .then().log().all()
                .statusCode(201);

        RestAssured.given().log().all()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(reservation)
                .when().post("/api/reservations")
                .then().log().all()
                .statusCode(409);
    }

    @Test
    void 과거_시간_예약시_422() {
        String token = login("user1@test.com", "password1");
        Map<String, Object> reservation = new HashMap<>();
        reservation.put("themeId", 1);
        reservation.put("date", "2024-01-01");
        reservation.put("timeId", 1);

        RestAssured.given().log().all()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(reservation)
                .when().post("/api/reservations")
                .then().log().all()
                .statusCode(422);
    }

    @Test
    void 취소한_슬롯_재예약_가능() {
        String token = login("user1@test.com", "password1");
        Map<String, Object> reservation = new HashMap<>();
        reservation.put("themeId", 1);
        reservation.put("date", "2026-12-30");
        reservation.put("timeId", 1);

        int reservationId = RestAssured.given().log().all()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(reservation)
                .when().post("/api/reservations")
                .then().log().all()
                .statusCode(201)
                .extract().jsonPath().getInt("id");

        RestAssured.given().log().all()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .when().delete("/api/reservations/" + reservationId)
                .then().log().all()
                .statusCode(204);

        RestAssured.given().log().all()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(reservation)
                .when().post("/api/reservations")
                .then().log().all()
                .statusCode(201);
    }

    @Test
    void 다른_회원이_예약_삭제시_403() {
        String ownerToken = login("user1@test.com", "password1");
        Map<String, Object> reservation = new HashMap<>();
        reservation.put("themeId", 1);
        reservation.put("date", "2026-12-30");
        reservation.put("timeId", 1);

        int reservationId = RestAssured.given().log().all()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + ownerToken)
                .contentType(ContentType.JSON)
                .body(reservation)
                .when().post("/api/reservations")
                .then().statusCode(201)
                .extract().jsonPath().getInt("id");

        String otherToken = login("user2@test.com", "password2");
        RestAssured.given().log().all()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + otherToken)
                .when().delete("/api/reservations/" + reservationId)
                .then().log().all()
                .statusCode(403);
    }

    @Test
    void 매니저는_다른_회원_예약도_삭제_가능() {
        String ownerToken = login("user1@test.com", "password1");
        Map<String, Object> reservation = new HashMap<>();
        reservation.put("themeId", 1);
        reservation.put("date", "2026-12-29");
        reservation.put("timeId", 1);

        int reservationId = RestAssured.given().log().all()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + ownerToken)
                .contentType(ContentType.JSON)
                .body(reservation)
                .when().post("/api/reservations")
                .then().statusCode(201)
                .extract().jsonPath().getInt("id");

        String managerToken = login("admin@test.com", "admin123");
        RestAssured.given().log().all()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + managerToken)
                .when().delete("/api/reservations/" + reservationId)
                .then().log().all()
                .statusCode(204);
    }

    private String login(String email, String password) {
        Map<String, String> body = new HashMap<>();
        body.put("email", email);
        body.put("password", password);
        return RestAssured.given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post("/login")
                .then().statusCode(200)
                .extract().jsonPath().getString("accessToken");
    }
}
