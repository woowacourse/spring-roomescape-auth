package roomescape;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Component;
import roomescape.exception.UnauthorizedException;

@Component
public class TokenProvider {

    private static final String SECRET_KEY = "roomescape-auth-token-secret";
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String TOKEN_SEPARATOR = ".";

    public String createToken(String memberId) {
        String payload = encode(memberId);
        String signature = sign(payload);
        return payload + TOKEN_SEPARATOR + signature;
    }

    public String extractMemberId(String token) {
        String[] tokenParts = token.split("\\" + TOKEN_SEPARATOR);
        if (tokenParts.length != 2) {
            throw new UnauthorizedException();
        }

        String payload = tokenParts[0];
        String signature = tokenParts[1];
        if (!sign(payload).equals(signature)) {
            throw new UnauthorizedException();
        }

        return decode(payload);
    }

    private String encode(String value) {
        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private String decode(String value) {
        return new String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8);
    }

    private String sign(String payload) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8),
                    HMAC_ALGORITHM);
            mac.init(keySpec);
            byte[] signature = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(signature);
        } catch (Exception e) {
            throw new IllegalStateException("토큰 서명 생성에 실패했습니다.", e);
        }
    }
}
