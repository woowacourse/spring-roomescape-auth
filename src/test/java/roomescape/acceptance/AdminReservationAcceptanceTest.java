package roomescape.acceptance;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import roomescape.domain.Role;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class AdminReservationAcceptanceTest {

    private static final String AUTHORIZATION = "Authorization";
    private static final String MANAGER_NAME = "관리자";

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
    }

    @Test
    void GET_admin_reservations_목록을_조회한다() {
        insertTheme(1L, "테마");
        insertTime(1L, "10:00");
        insertReservation("브라운", 1L, "2026-05-06", 1L);

        RestAssured.given().log().all()
                .header(AUTHORIZATION, managerBearer())
                .when().get("/admin/reservations")
                .then().log().all()
                .statusCode(200)
                .body("reservations.size()", is(1))
                .body("reservations[0].name", equalTo("브라운"));
    }

    @Test
    void GET_admin_reservations_name으로_필터링한다() {
        insertTheme(1L, "테마");
        insertTime(1L, "10:00");
        insertReservation("브라운", 1L, "2026-05-01", 1L);
        insertReservation("다른사람", 1L, "2026-05-02", 1L);
        insertReservation("브라운", 1L, "2026-05-03", 1L);

        RestAssured.given().log().all()
                .header(AUTHORIZATION, managerBearer())
                .when().get("/admin/reservations?name=브라운")
                .then().log().all()
                .statusCode(200)
                .body("reservations.size()", is(2))
                .body("reservations.name", org.hamcrest.Matchers.everyItem(equalTo("브라운")));
    }

    @Test
    void GET_admin_reservations_name이_빈_문자열이면_400과_메시지를_반환한다() {
        RestAssured.given().log().all()
                .header(AUTHORIZATION, managerBearer())
                .when().get("/admin/reservations?name=")
                .then().log().all()
                .statusCode(400)
                .body("message", equalTo("name은(는) 최소 1자 이상이어야 합니다."));
    }

    @Test
    void GET_admin_reservations_MEMBER_토큰이면_403과_메시지를_반환한다() {
        insertUser("브라운", "MEMBER");

        RestAssured.given().log().all()
                .header(AUTHORIZATION, AuthTestSupport.bearer("브라운@test.com", Role.MEMBER))
                .when().get("/admin/reservations")
                .then().log().all()
                .statusCode(403)
                .body("message", equalTo("접근 권한이 없습니다. 관리자만 이용할 수 있습니다."));
    }

    @Test
    void GET_admin_reservations_토큰이_없으면_401과_메시지를_반환한다() {
        RestAssured.given().log().all()
                .when().get("/admin/reservations")
                .then().log().all()
                .statusCode(401)
                .body("message", equalTo("인증이 필요합니다. 로그인 후 이용해주세요."));
    }

    @Test
    void DELETE_admin_reservations_id_예약을_삭제한다() {
        insertTheme(1L, "테마");
        insertTime(1L, "10:00");
        insertReservation("브라운", 1L, "2026-05-06", 1L);

        RestAssured.given().log().all()
                .header(AUTHORIZATION, managerBearer())
                .when().delete("/admin/reservations/1")
                .then().log().all()
                .statusCode(200);
    }

    @Test
    void DELETE_admin_reservations_id_없는_id면_404과_메시지를_반환한다() {
        RestAssured.given().log().all()
                .header(AUTHORIZATION, managerBearer())
                .when().delete("/admin/reservations/9999")
                .then().log().all()
                .statusCode(404)
                .body("message", equalTo("예약을(를) 찾을 수 없습니다. id=9999"));
    }

    private String managerBearer() {
        insertUser(MANAGER_NAME, "MANAGER");
        return AuthTestSupport.bearer(MANAGER_NAME + "@test.com", Role.MANAGER);
    }

    private void insertUser(String name, String role) {
        String username = name + "@test.com";
        try {
            jdbcTemplate.update(
                    "INSERT INTO users(name, username, password, role) VALUES (?, ?, 'hash', ?)",
                    name, username, role);
        } catch (org.springframework.dao.DuplicateKeyException ignored) {
        }
    }

    private void insertTheme(Long id, String name) {
        jdbcTemplate.update(
                "INSERT INTO theme(id, name, description, thumbnail_image_url) VALUES (?, ?, '설명', 'https://thumbnail.url')",
                id, name);
    }

    private void insertTime(Long id, String startAt) {
        jdbcTemplate.update("INSERT INTO reservation_time(id, start_at) VALUES (?, ?)", id, startAt);
    }

    private void insertReservation(String name, Long themeId, String date, Long timeId) {
        String username = name + "@test.com";
        insertUser(name, "MEMBER");
        Long userId = jdbcTemplate.queryForObject(
                "SELECT id FROM users WHERE username = ?", Long.class, username);
        jdbcTemplate.update(
                "INSERT INTO reservation(user_id, theme_id, date, time_id) VALUES (?, ?, ?, ?)",
                userId, themeId, date, timeId);
    }
}