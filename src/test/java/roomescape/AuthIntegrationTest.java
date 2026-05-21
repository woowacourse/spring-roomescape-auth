package roomescape;

import static org.assertj.core.api.Assertions.assertThat;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class AuthIntegrationTest {

    @LocalServerPort
    private int port;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
    }

    @Test
    void 이메일과_비밀번호로_로그인하면_세션과_토큰이_모두_발급된다() {
        Map<String, Object> request = Map.of(
                "email", "iq@roomescape.com",
                "password", "iqpass"
        );

        ExtractableResponse<Response> response = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(request)
                .when().post("/login")
                .then().log().all()
                .statusCode(200)
                .extract();

        assertThat(response.jsonPath().getString("email")).isEqualTo("iq@roomescape.com");
        assertThat(response.jsonPath().getString("name")).isEqualTo("아이큐");
        assertThat(response.cookie("JSESSIONID")).isNotBlank();
        assertThat(response.jsonPath().getString("accessToken")).isNotBlank();
    }

    @Test
    void 잘못된_비밀번호로_로그인하면_401을_반환한다() {
        Map<String, Object> request = Map.of(
                "email", "iq@roomescape.com",
                "password", "wrongpass"
        );

        Map<String, Object> response = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(request)
                .when().post("/login")
                .then().log().all()
                .statusCode(401)
                .extract().jsonPath().getMap(".");

        assertThat(response.get("message")).isEqualTo("이메일 또는 비밀번호가 올바르지 않습니다.");
    }

    @Test
    void 존재하지_않는_이메일로_로그인하면_401을_반환한다() {
        Map<String, Object> request = Map.of(
                "email", "nobody@roomescape.com",
                "password", "iqpass"
        );

        Map<String, Object> response = RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(request)
                .when().post("/login")
                .then().log().all()
                .statusCode(401)
                .extract().jsonPath().getMap(".");

        assertThat(response.get("message")).isEqualTo("이메일 또는 비밀번호가 올바르지 않습니다.");
    }

    @Test
    void 이메일이_없으면_400을_반환한다() {
        Map<String, Object> request = Map.of("password", "iqpass");

        RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(request)
                .when().post("/login")
                .then().log().all()
                .statusCode(400);
    }

    @Test
    void 세션으로_본인_정보를_조회할_수_있다() {
        String sessionId = AuthTestSupport.loginAndGetCookie("iq@roomescape.com", "iqpass");

        Map<String, Object> response = RestAssured.given().log().all()
                .cookie("JSESSIONID", sessionId)
                .when().get("/login/check")
                .then().log().all()
                .statusCode(200)
                .extract().jsonPath().getMap(".");

        assertThat(response.get("email")).isEqualTo("iq@roomescape.com");
        assertThat(response.get("name")).isEqualTo("아이큐");
    }

    @Test
    void 로그인하지_않고_본인_정보를_조회하면_401을_반환한다() {
        RestAssured.given().log().all()
                .when().get("/login/check")
                .then().log().all()
                .statusCode(401);
    }

    @Test
    void 로그아웃하면_세션이_무효화된다() {
        String sessionId = AuthTestSupport.loginAndGetCookie("iq@roomescape.com", "iqpass");

        RestAssured.given().log().all()
                .cookie("JSESSIONID", sessionId)
                .when().post("/logout")
                .then().log().all()
                .statusCode(204);

        RestAssured.given().log().all()
                .cookie("JSESSIONID", sessionId)
                .when().get("/login/check")
                .then().log().all()
                .statusCode(401);
    }

    @Test
    void Bearer_토큰으로_본인_정보를_조회할_수_있다() {
        String token = AuthTestSupport.loginAndGetToken("iq@roomescape.com", "iqpass");

        Map<String, Object> response = RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .when().get("/login/check")
                .then().log().all()
                .statusCode(200)
                .extract().jsonPath().getMap(".");

        assertThat(response.get("email")).isEqualTo("iq@roomescape.com");
        assertThat(response.get("name")).isEqualTo("아이큐");
    }

    @Test
    void 유효하지_않은_토큰으로_요청하면_401을_반환한다() {
        RestAssured.given().log().all()
                .header("Authorization", "Bearer invalid.token.value")
                .when().get("/login/check")
                .then().log().all()
                .statusCode(401);
    }

    @Test
    void Bearer_접두어가_없으면_토큰으로_인식하지_않는다() {
        String token = AuthTestSupport.loginAndGetToken("iq@roomescape.com", "iqpass");

        RestAssured.given().log().all()
                .header("Authorization", token)
                .when().get("/login/check")
                .then().log().all()
                .statusCode(401);
    }

    @Test
    void 토큰으로_예약을_생성할_수_있다() {
        String token = AuthTestSupport.loginAndGetToken("iq@roomescape.com", "iqpass");

        Map<String, Object> reservation = Map.of(
                "date", java.time.LocalDate.now().plusDays(1).toString(),
                "timeId", createTime(),
                "themeId", createTheme()
        );

        Map<String, Object> result = RestAssured.given().log().all()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(reservation)
                .when().post("/reservations")
                .then().log().all()
                .statusCode(201)
                .extract().jsonPath().getMap(".");

        assertThat(result.get("name")).isEqualTo("아이큐");
    }

    private int createTime() {
        return RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("startAt", "10:00"))
                .when().post("/admin/times")
                .then().statusCode(201)
                .extract().path("id");
    }

    private int createTheme() {
        return RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("name", "공포", "description", "desc", "thumbnailUrl", "url"))
                .when().post("/admin/themes")
                .then().statusCode(201)
                .extract().path("id");
    }
}
