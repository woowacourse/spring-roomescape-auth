package roomescape;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.util.Map;

public final class AuthTestSupport {

    public static final String IQ_EMAIL = "iq@roomescape.com";
    public static final String IQ_PASSWORD = "iqpass";
    public static final String BROWN_EMAIL = "brown@roomescape.com";
    public static final String BROWN_PASSWORD = "brownpass";

    private AuthTestSupport() {
    }

    public static String loginAndGetCookie(String email, String password) {
        return RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("email", email, "password", password))
                .when().post("/login")
                .then().statusCode(200)
                .extract().cookie("JSESSIONID");
    }
}
