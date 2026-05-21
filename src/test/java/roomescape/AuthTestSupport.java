package roomescape;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import java.util.Map;

public final class AuthTestSupport {

    public static final String IQ_EMAIL = "iq@roomescape.com";
    public static final String IQ_PASSWORD = "iqpass";
    public static final String BROWN_EMAIL = "brown@roomescape.com";
    public static final String BROWN_PASSWORD = "brownpass";

    private AuthTestSupport() {
    }

    public static String loginAndGetCookie(String email, String password) {
        return login(email, password).cookie("JSESSIONID");
    }

    public static String loginAndGetToken(String email, String password) {
        return login(email, password).jsonPath().getString("accessToken");
    }

    public static ExtractableResponse<Response> login(String email, String password) {
        return RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("email", email, "password", password))
                .when().post("/login")
                .then().statusCode(200)
                .extract();
    }
}
