package task.demo.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Binds JWT-related properties from application.properties.
 * <p>
 * Properties:
 * - app.jwt.secret                        — HMAC-SHA256 signing key (Base64-encoded)
 * - app.jwt.access-token-expiration-ms    — Access token TTL in milliseconds (default: 15 min)
 * - app.jwt.refresh-token-expiration-ms   — Refresh token TTL in milliseconds (default: 7 days)
 */
@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "app.jwt")
public class JwtConfig {

    private String secret;

    private long accessTokenExpirationMs = 900_000;        // 15 minutes

    private long refreshTokenExpirationMs = 604_800_000;   // 7 days
}
