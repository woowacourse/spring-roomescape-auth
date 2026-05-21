package roomescape.fixture;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import roomescape.acceptance.AuthTestSupport;
import roomescape.domain.Role;

public final class DbFixtures {

    private DbFixtures() {
    }

    public static long insertUser(JdbcTemplate jdbc, String name, Role role) {
        String username = name + "@test.com";
        try {
            jdbc.update(
                    "INSERT INTO users(name, username, password, role) VALUES (?, ?, 'hash', ?)",
                    name, username, role.name());
        } catch (DuplicateKeyException ignored) {
        }
        return jdbc.queryForObject("SELECT id FROM users WHERE username = ?", Long.class, username);
    }

    public static long insertMember(JdbcTemplate jdbc, String name) {
        return insertUser(jdbc, name, Role.MEMBER);
    }

    public static long insertManager(JdbcTemplate jdbc, String name) {
        return insertUser(jdbc, name, Role.MANAGER);
    }

    public static void insertTheme(JdbcTemplate jdbc, long id, String name) {
        jdbc.update(
                "INSERT INTO theme(id, name, description, thumbnail_image_url) VALUES (?, ?, '설명', 'https://thumbnail.url')",
                id, name);
    }

    public static void insertTime(JdbcTemplate jdbc, long id, String startAt) {
        jdbc.update("INSERT INTO reservation_time(id, start_at) VALUES (?, ?)", id, startAt);
    }

    public static long insertReservation(JdbcTemplate jdbc, String name, long themeId, String date, long timeId) {
        long userId = insertMember(jdbc, name);
        jdbc.update(
                "INSERT INTO reservation(user_id, theme_id, date, time_id) VALUES (?, ?, ?, ?)",
                userId, themeId, date, timeId);
        return userId;
    }

    public static String memberBearer(JdbcTemplate jdbc, String name) {
        long userId = insertMember(jdbc, name);
        return AuthTestSupport.bearer(userId, name + "@test.com", Role.MEMBER);
    }

    public static String managerBearer(JdbcTemplate jdbc, String name) {
        long userId = insertManager(jdbc, name);
        return AuthTestSupport.bearer(userId, name + "@test.com", Role.MANAGER);
    }
}
