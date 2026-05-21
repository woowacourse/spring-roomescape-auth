package roomescape.admin;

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

import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AdminE2ETest {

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

        jdbcTemplate.update("INSERT INTO store (name) VALUES (?)", "강남점");   // id = 1
        jdbcTemplate.update("INSERT INTO store (name) VALUES (?)", "홍대점");   // id = 2

        jdbcTemplate.update("INSERT INTO reservation_time (start_at) VALUES (?)", "10:00");
        jdbcTemplate.update("INSERT INTO theme (name, description, thumbnail, store_id) VALUES (?, ?, ?, ?)",
                "공포", "무서운 테마", "thumb.png", 1L);   // 강남점 테마 id = 1
        jdbcTemplate.update("INSERT INTO theme (name, description, thumbnail, store_id) VALUES (?, ?, ?, ?)",
                "추리", "추리 테마", "thumb2.png", 2L);   // 홍대점 테마 id = 2
        jdbcTemplate.update("INSERT INTO member (email, password, name, role, store_id) VALUES (?, ?, ?, ?, ?)",
                "asher@test.com", "1234", "어셔", "ADMIN", 1L);          // 강남점 매니저 id = 1
        jdbcTemplate.update("INSERT INTO member (email, password, name, role, store_id) VALUES (?, ?, ?, ?, ?)",
                "leser@test.com", "1234", "레서", "NORMAL", null);       // 일반 사용자 id = 2
        jdbcTemplate.update("INSERT INTO member (email, password, name, role, store_id) VALUES (?, ?, ?, ?, ?)",
                "hong@test.com", "1234", "홍대매니저", "ADMIN", 2L);       // 홍대점 매니저 id = 3
    }

    private String loginAndGetToken(String email, String password) {
        Map<String, Object> body = Map.of("email", email, "password", password);
        return RestAssured.given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post("/login")
                .then().extract().jsonPath().getString("accessToken");
    }

    @Test
    @DisplayName("DELETE /admin/times/{id} - 예약이 있는 시간은 삭제 불가 409 반환한다")
    void removeTime_inUse() {
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                1L, LocalDate.now().plusDays(1).toString(), 1L, 1L);
        String token = loginAndGetToken("asher@test.com", "1234");

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .when().delete("/admin/times/1")
                .then().log().all()
                .statusCode(409)
                .body("errorCode", is("RESERVATION_TIME_IN_USE"));
    }

    @Test
    @DisplayName("DELETE /admin/themes/{id} - 자기 매장 테마라도 예약이 있으면 409 THEME_IN_USE")
    void removeTheme_inUse() {
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                1L, LocalDate.now().plusDays(1).toString(), 1L, 1L);
        String token = loginAndGetToken("asher@test.com", "1234");

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .when().delete("/admin/themes/1")
                .then().log().all()
                .statusCode(409)
                .body("errorCode", is("THEME_IN_USE"));
    }

    @Test
    @DisplayName("POST /admin/themes - 이름이 빈 문자열이면 400 INVALID_INPUT와 fieldErrors를 반환한다")
    void createTheme_blankName() {
        String token = loginAndGetToken("asher@test.com", "1234");
        Map<String, String> body = new HashMap<>();
        body.put("name", "");
        body.put("description", "무서운 테마");
        body.put("thumbnail", "thumb.png");

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(body)
                .when().post("/admin/themes")
                .then().log().all()
                .statusCode(400)
                .body("errorCode", is("INVALID_INPUT"))
                .body("fieldErrors.field", hasItem("name"));
    }

    @Test
    @DisplayName("POST /admin/themes - 모든 필드가 null이면 fieldErrors에 3개 모두 담긴다")
    void createTheme_allFieldsNull() {
        String token = loginAndGetToken("asher@test.com", "1234");
        Map<String, String> body = new HashMap<>();
        body.put("name", null);
        body.put("description", null);
        body.put("thumbnail", null);

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(body)
                .when().post("/admin/themes")
                .then().log().all()
                .statusCode(400)
                .body("errorCode", is("INVALID_INPUT"))
                .body("fieldErrors.size()", is(3));
    }

    @Test
    @DisplayName("POST /admin/times - 시작 시간이 null이면 400 INVALID_INPUT을 반환한다")
    void createTime_nullStartAt() {
        String token = loginAndGetToken("asher@test.com", "1234");
        Map<String, String> body = new HashMap<>();
        body.put("startAt", null);

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(body)
                .when().post("/admin/times")
                .then().log().all()
                .statusCode(400)
                .body("errorCode", is("INVALID_INPUT"))
                .body("fieldErrors.field", hasItem("startAt"));
    }

    @Test
    @DisplayName("POST /admin/times - 잘못된 시간 형식이면 400 INVALID_REQUEST_FORMAT을 반환한다")
    void createTime_invalidTimeFormat() {
        String token = loginAndGetToken("asher@test.com", "1234");
        Map<String, String> body = new HashMap<>();
        body.put("startAt", "10시");

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(body)
                .when().post("/admin/times")
                .then().log().all()
                .statusCode(400)
                .body("errorCode", is("INVALID_REQUEST"));
    }

    @Test
    @DisplayName("GET /admin/reservations - 매니저는 자기 매장의 예약만 조회한다")
    void getReservations_managerScoped() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalDate dayAfter = LocalDate.now().plusDays(2);

        jdbcTemplate.update("INSERT INTO reservation_time (start_at) VALUES (?)", "14:00");
        // 강남점 예약 (theme 1)
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                2L, tomorrow.toString(), 1L, 1L);
        // 홍대점 예약 (theme 2)
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                2L, dayAfter.toString(), 2L, 2L);

        String gangnamToken = loginAndGetToken("asher@test.com", "1234");

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + gangnamToken)
                .when().get("/admin/reservations")
                .then().log().all()
                .statusCode(200)
                .body("size()", is(1))
                .body("[0].theme.name", is("공포"));
    }

    @Test
    @DisplayName("GET /admin/reservations - 매니저는 자기 매장 예약이 없으면 빈 배열을 반환한다")
    void getReservations_empty() {
        String token = loginAndGetToken("asher@test.com", "1234");

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .when().get("/admin/reservations")
                .then().log().all()
                .statusCode(200)
                .body("size()", is(0));
    }

    @Test
    @DisplayName("GET /admin/reservations - 로그인하지 않으면 401을 반환한다")
    void getReservations_unauthorized() {
        RestAssured.given().log().all()
                .when().get("/admin/reservations")
                .then().log().all()
                .statusCode(401)
                .body("errorCode", is("UNAUTHORIZED"));
    }

    @Test
    @DisplayName("GET /admin/reservations - NORMAL 사용자는 403 FORBIDDEN")
    void getReservations_forbiddenForNormal() {
        String token = loginAndGetToken("leser@test.com", "1234");

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .when().get("/admin/reservations")
                .then().log().all()
                .statusCode(403)
                .body("errorCode", is("FORBIDDEN"));
    }

    @Test
    @DisplayName("DELETE /admin/reservations/{id} - 다른 매장의 예약을 삭제하려 하면 403 FORBIDDEN")
    void deleteReservation_otherStore_forbidden() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        // 홍대점 예약
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                2L, tomorrow.toString(), 1L, 2L);

        String gangnamToken = loginAndGetToken("asher@test.com", "1234");

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + gangnamToken)
                .when().delete("/admin/reservations/1")
                .then().log().all()
                .statusCode(403)
                .body("errorCode", is("FORBIDDEN"));
    }

    @Test
    @DisplayName("DELETE /admin/reservations/{id} - 자기 매장의 예약은 삭제할 수 있다")
    void deleteReservation_sameStore_success() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                2L, tomorrow.toString(), 1L, 1L);

        String gangnamToken = loginAndGetToken("asher@test.com", "1234");

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + gangnamToken)
                .when().delete("/admin/reservations/1")
                .then().log().all()
                .statusCode(204);
    }

    @Test
    @DisplayName("PATCH /admin/reservations/{id} - 매니저가 자기 매장 예약을 변경하면 200")
    void updateReservation_sameStore_success() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalDate newDate = LocalDate.now().plusDays(3);
        jdbcTemplate.update("INSERT INTO reservation_time (start_at) VALUES (?)", "14:00");
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                2L, tomorrow.toString(), 1L, 1L);

        String gangnamToken = loginAndGetToken("asher@test.com", "1234");
        Map<String, Object> body = new HashMap<>();
        body.put("date", newDate.toString());
        body.put("timeId", 2);

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + gangnamToken)
                .contentType(ContentType.JSON)
                .body(body)
                .when().patch("/admin/reservations/1")
                .then().log().all()
                .statusCode(200)
                .body("id", is(1))
                .body("date", is(newDate.toString()))
                .body("time.id", is(2));
    }

    @Test
    @DisplayName("PATCH /admin/reservations/{id} - 다른 매장 예약을 변경하려 하면 403 FORBIDDEN")
    void updateReservation_otherStore_forbidden() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalDate newDate = LocalDate.now().plusDays(3);
        // 홍대점 예약
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                2L, tomorrow.toString(), 1L, 2L);

        String gangnamToken = loginAndGetToken("asher@test.com", "1234");
        Map<String, Object> body = new HashMap<>();
        body.put("date", newDate.toString());
        body.put("timeId", 1);

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + gangnamToken)
                .contentType(ContentType.JSON)
                .body(body)
                .when().patch("/admin/reservations/1")
                .then().log().all()
                .statusCode(403)
                .body("errorCode", is("FORBIDDEN"));
    }

    @Test
    @DisplayName("PATCH /admin/reservations/{id} - 로그인하지 않으면 401")
    void updateReservation_unauthorized() {
        Map<String, Object> body = new HashMap<>();
        body.put("date", LocalDate.now().plusDays(3).toString());
        body.put("timeId", 1);

        RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(body)
                .when().patch("/admin/reservations/1")
                .then().log().all()
                .statusCode(401)
                .body("errorCode", is("UNAUTHORIZED"));
    }

    @Test
    @DisplayName("DELETE /admin/themes/{id} - 다른 매장의 테마를 삭제하려 하면 403 FORBIDDEN")
    void deleteTheme_otherStore_forbidden() {
        String gangnamToken = loginAndGetToken("asher@test.com", "1234");

        RestAssured.given().log().all()
                .header("Authorization", "Bearer " + gangnamToken)
                .when().delete("/admin/themes/2")
                .then().log().all()
                .statusCode(403)
                .body("errorCode", is("FORBIDDEN"));
    }
}
