package roomescape.reservation;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ReservationE2ETest {

    @LocalServerPort
    int port;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;

        jdbcTemplate.update("DELETE FROM reservation");
        jdbcTemplate.update("DELETE FROM reservation_time");
        jdbcTemplate.update("DELETE FROM theme");
        jdbcTemplate.update("DELETE FROM member");
        jdbcTemplate.update("DELETE FROM store");
        jdbcTemplate.update("ALTER TABLE reservation ALTER COLUMN id RESTART WITH 1");
        jdbcTemplate.update("ALTER TABLE reservation_time ALTER COLUMN id RESTART WITH 1");
        jdbcTemplate.update("ALTER TABLE theme ALTER COLUMN id RESTART WITH 1");
        jdbcTemplate.update("ALTER TABLE member ALTER COLUMN id RESTART WITH 1");
        jdbcTemplate.update("ALTER TABLE store ALTER COLUMN id RESTART WITH 1");

        jdbcTemplate.update("INSERT INTO store (name) VALUES (?)", "강남점");
        jdbcTemplate.update("INSERT INTO reservation_time (start_at) VALUES (?)", "10:00");
        jdbcTemplate.update("INSERT INTO theme (name, description, thumbnail, store_id) VALUES (?, ?, ?, ?)",
                "공포", "무서운 테마", "thumb.png", 1L);
        jdbcTemplate.update("INSERT INTO member (email, password, name, role, store_id) VALUES (?, ?, ?, ?, ?)",
                "asher@test.com", "1234", "어셔", "NORMAL", null);
        jdbcTemplate.update("INSERT INTO member (email, password, name, role, store_id) VALUES (?, ?, ?, ?, ?)",
                "leser@test.com", "1234", "레서", "NORMAL", null);
    }

    private String loginAndGetToken(String email, String password) {
        Map<String, Object> body = Map.of("email", email, "password", password);
        return RestAssured.given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post("/login")
                .then().extract().jsonPath().getString("accessToken");
    }

    // ===== POST /reservations =====

    @Test
    @DisplayName("POST /reservations - 로그인한 사용자가 예약을 생성하면 201과 예약 정보를 반환한다")
    void createReservation() {
        String token = loginAndGetToken("asher@test.com", "1234");
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        Map<String, Object> body = new HashMap<>();
        body.put("date", tomorrow.toString());
        body.put("timeId", 1);
        body.put("themeId", 1);

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(body)
                .when().post("/reservations")
                .then().log().all()
                .statusCode(201)
                .body("id", notNullValue())
                .body("member.name", is("어셔"))
                .body("date", is(tomorrow.toString()))
                .body("time.id", is(1))
                .body("theme.id", is(1));
    }

    @Test
    @DisplayName("POST /reservations - 로그인하지 않으면 401을 반환한다")
    void createReservation_unauthorized() {
        Map<String, Object> body = new HashMap<>();
        body.put("date", LocalDate.now().plusDays(1).toString());
        body.put("timeId", 1);
        body.put("themeId", 1);

        RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post("/reservations")
                .then().log().all()
                .statusCode(401)
                .body("errorCode", is("UNAUTHORIZED"));
    }

    @Test
    @DisplayName("POST /reservations - 존재하지 않는 시간 ID로 예약을 생성하면 404를 반환한다")
    void createReservation_invalidTimeId() {
        String token = loginAndGetToken("asher@test.com", "1234");
        Map<String, Object> body = new HashMap<>();
        body.put("date", "2025-12-25");
        body.put("timeId", 999);
        body.put("themeId", 1);

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(body)
                .when().post("/reservations")
                .then().log().all()
                .statusCode(404);
    }

    @Test
    @DisplayName("POST /reservations - 과거 일시로 예약 시 400 PAST_DATETIME을 반환한다")
    void createReservation_pastDateTime() {
        String token = loginAndGetToken("asher@test.com", "1234");
        Map<String, Object> body = new HashMap<>();
        body.put("date", LocalDate.of(2020, 1, 1).toString());
        body.put("timeId", 1);
        body.put("themeId", 1);

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(body)
                .when().post("/reservations")
                .then().log().all()
                .statusCode(400)
                .body("errorCode", is("RESERVATION_PAST_DATETIME"));
    }

    @Test
    @DisplayName("POST /reservations - 같은 날짜+시간+테마 중복은 409 DUPLICATE를 반환한다")
    void createReservation_duplicate() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                1L, tomorrow.toString(), 1L, 1L);
        String token = loginAndGetToken("leser@test.com", "1234");

        Map<String, Object> body = new HashMap<>();
        body.put("date", tomorrow.toString());
        body.put("timeId", 1);
        body.put("themeId", 1);

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(body)
                .when().post("/reservations")
                .then().log().all()
                .statusCode(409)
                .body("errorCode", is("RESERVATION_DUPLICATE"));
    }

    // ===== GET /reservations =====

    @Test
    @DisplayName("GET /reservations - 로그인한 회원의 예약만 반환된다")
    void getMyReservations() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        jdbcTemplate.update("INSERT INTO reservation_time(start_at) VALUES (?)", "14:00");
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                1L, tomorrow.toString(), 1L, 1L);
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                1L, tomorrow.toString(), 2L, 1L);
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                2L, tomorrow.plusDays(1).toString(), 1L, 1L);

        String token = loginAndGetToken("asher@test.com", "1234");

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .when().get("/reservations")
                .then().log().all()
                .statusCode(200)
                .body("size()", is(2))
                .body("member.name", everyItem(is("어셔")));
    }

    @Test
    @DisplayName("GET /reservations - 로그인하지 않으면 401을 반환한다")
    void getReservations_unauthorized() {
        RestAssured.given().log().all()
                .when().get("/reservations")
                .then().log().all()
                .statusCode(401)
                .body("errorCode", is("UNAUTHORIZED"));
    }

    @Test
    @DisplayName("GET /reservations - 예약이 없으면 빈 배열을 반환한다")
    void getMyReservations_empty() {
        String token = loginAndGetToken("asher@test.com", "1234");

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .when().get("/reservations")
                .then().log().all()
                .statusCode(200)
                .body("size()", is(0));
    }

    // ===== DELETE /reservations/{id} =====

    @Test
    @DisplayName("DELETE /reservations/{id} - 본인의 미래 예약을 취소한다")
    void cancelMyReservation() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                1L, tomorrow.toString(), 1L, 1L);
        String token = loginAndGetToken("asher@test.com", "1234");

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .when().delete("/reservations/1")
                .then().log().all()
                .statusCode(204);

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM reservation WHERE id = 1", Integer.class);
        assertThat(count).isZero();
    }

    @Test
    @DisplayName("DELETE /reservations/{id} - 존재하지 않는 예약 취소 시 404을 반환한다")
    void cancelReservation_notFound() {
        String token = loginAndGetToken("asher@test.com", "1234");

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .when().delete("/reservations/999")
                .then().log().all()
                .statusCode(404)
                .body("errorCode", is("RESERVATION_NOT_FOUND"));
    }

    @Test
    @DisplayName("DELETE /reservations/{id} - 다른 회원의 예약은 취소할 수 없다 (403)")
    void cancelOthersReservation_forbidden() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                1L, tomorrow.toString(), 1L, 1L);
        String token = loginAndGetToken("leser@test.com", "1234");

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .when().delete("/reservations/1")
                .then().log().all()
                .statusCode(403)
                .body("errorCode", is("RESERVATION_FORBIDDEN"));
    }

    @Test
    @DisplayName("DELETE /reservations/{id} - 이미 지난 예약 취소 시 400 EXPIRED를 반환한다")
    void cancelReservation_expired() {
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                1L, LocalDate.now().minusDays(1).toString(), 1L, 1L);
        String token = loginAndGetToken("asher@test.com", "1234");

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .when().delete("/reservations/1")
                .then().log().all()
                .statusCode(400)
                .body("errorCode", is("RESERVATION_EXPIRED"));
    }

    @Test
    @DisplayName("DELETE /reservations/{id} - 로그인하지 않으면 401을 반환한다")
    void cancelReservation_unauthorized() {
        RestAssured.given().log().all()
                .when().delete("/reservations/1")
                .then().log().all()
                .statusCode(401)
                .body("errorCode", is("UNAUTHORIZED"));
    }

    // ===== PATCH /reservations/{id} =====

    @Test
    @DisplayName("PATCH /reservations/{id} - 본인 예약 날짜를 변경한다")
    void updateMyReservation() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalDate newDate = LocalDate.now().plusDays(3);
        jdbcTemplate.update("INSERT INTO reservation_time (start_at) VALUES (?)", "14:00");
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                1L, tomorrow.toString(), 1L, 1L);

        String token = loginAndGetToken("asher@test.com", "1234");
        Map<String, Object> body = new HashMap<>();
        body.put("date", newDate.toString());
        body.put("timeId", 2);

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(body)
                .when().patch("/reservations/1")
                .then().log().all()
                .statusCode(200)
                .body("id", is(1))
                .body("date", is(newDate.toString()))
                .body("time.id", is(2));
    }

    @Test
    @DisplayName("PATCH /reservations/{id} - 존재하지 않으면 404를 반환한다")
    void updateReservation_notFound() {
        String token = loginAndGetToken("asher@test.com", "1234");
        Map<String, Object> body = new HashMap<>();
        body.put("date", LocalDate.now().plusDays(3).toString());
        body.put("timeId", 1);

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(body)
                .when().patch("/reservations/999")
                .then().log().all()
                .statusCode(404)
                .body("errorCode", is("RESERVATION_NOT_FOUND"));
    }

    @Test
    @DisplayName("PATCH /reservations/{id} - 다른 회원의 예약은 변경할 수 없다 (403)")
    void updateOthersReservation_forbidden() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                1L, tomorrow.toString(), 1L, 1L);
        String token = loginAndGetToken("leser@test.com", "1234");

        Map<String, Object> body = new HashMap<>();
        body.put("date", LocalDate.now().plusDays(3).toString());
        body.put("timeId", 1);

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(body)
                .when().patch("/reservations/1")
                .then().log().all()
                .statusCode(403)
                .body("errorCode", is("RESERVATION_FORBIDDEN"));
    }

    @Test
    @DisplayName("PATCH /reservations/{id} - 만료된 예약은 변경 불가 400를 반환한다")
    void updateReservation_expired() {
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                1L, LocalDate.of(2020, 1, 1).toString(), 1L, 1L);
        String token = loginAndGetToken("asher@test.com", "1234");

        Map<String, Object> body = new HashMap<>();
        body.put("date", LocalDate.now().plusDays(3).toString());
        body.put("timeId", 1);

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(body)
                .when().patch("/reservations/1")
                .then().log().all()
                .statusCode(400)
                .body("errorCode", is("RESERVATION_EXPIRED"));
    }

    @Test
    @DisplayName("PATCH /reservations/{id} - 시간 데이터가 없다면 404를 반환한다")
    void updateReservation_timeNotFound() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                1L, tomorrow.toString(), 1L, 1L);
        String token = loginAndGetToken("asher@test.com", "1234");

        Map<String, Object> body = new HashMap<>();
        body.put("date", LocalDate.now().plusDays(3).toString());
        body.put("timeId", 999);

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(body)
                .when().patch("/reservations/1")
                .then().log().all()
                .statusCode(404)
                .body("errorCode", is("RESERVATION_TIME_NOT_FOUND"));
    }

    @Test
    @DisplayName("PATCH /reservations/{id} - 과거 일시로 변경 시 400 PAST_DATETIME을 반환한다")
    void updateReservation_pastDateTime() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                1L, tomorrow.toString(), 1L, 1L);
        String token = loginAndGetToken("asher@test.com", "1234");

        Map<String, Object> body = new HashMap<>();
        body.put("date", LocalDate.of(2020, 1, 1).toString());
        body.put("timeId", 1);

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(body)
                .when().patch("/reservations/1")
                .then().log().all()
                .statusCode(400)
                .body("errorCode", is("RESERVATION_PAST_DATETIME"));
    }

    @Test
    @DisplayName("PATCH /reservations/{id} - 다른 예약과 중복되면 409")
    void updateReservation_conflictsWithOther() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalDate dayAfter = LocalDate.now().plusDays(2);
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                1L, tomorrow.toString(), 1L, 1L);
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                2L, dayAfter.toString(), 1L, 1L);
        String token = loginAndGetToken("asher@test.com", "1234");

        Map<String, Object> body = new HashMap<>();
        body.put("date", dayAfter.toString());
        body.put("timeId", 1);

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(body)
                .when().patch("/reservations/1")
                .then().log().all()
                .statusCode(409)
                .body("errorCode", is("RESERVATION_DUPLICATE"));
    }

    @Test
    @DisplayName("PATCH /reservations/{id} - 로그인하지 않으면 401을 반환한다")
    void updateReservation_unauthorized() {
        Map<String, Object> body = new HashMap<>();
        body.put("date", LocalDate.now().plusDays(3).toString());
        body.put("timeId", 1);

        RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(body)
                .when().patch("/reservations/1")
                .then().log().all()
                .statusCode(401)
                .body("errorCode", is("UNAUTHORIZED"));
    }
}
