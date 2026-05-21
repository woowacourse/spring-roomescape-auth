package roomescape.theme.repository;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import roomescape.store.domain.Store;
import roomescape.theme.domain.Theme;

import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class ThemeRepository {

    private final JdbcTemplate jdbcTemplate;

    public ThemeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Theme save(Theme theme) {
        String sql = "INSERT INTO theme (name, description, thumbnail, store_id) VALUES (?,?,?,?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, theme.getName());
            ps.setString(2, theme.getDescription());
            ps.setString(3, theme.getThumbnail());
            ps.setLong(4, theme.getStoreId());
            return ps;
        }, keyHolder);

        long id = keyHolder.getKey().longValue();
        return new Theme(id, theme.getName(), theme.getDescription(), theme.getThumbnail(), theme.getStore());
    }

    public void remove(Long id) {
        String sql = "DELETE FROM theme WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    public Optional<Theme> findById(Long themeId) {
        String sql = """
                SELECT t.id AS theme_id, t.name AS theme_name, t.description AS theme_description,
                       t.thumbnail AS theme_thumbnail,
                       s.id AS store_id, s.name AS store_name
                FROM theme t
                JOIN store s ON t.store_id = s.id
                WHERE t.id = ?
                """;
        try {
            Theme theme = jdbcTemplate.queryForObject(sql, themeRowMapper(), themeId);
            return Optional.ofNullable(theme);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public List<Theme> findAll() {
        String sql = """
                SELECT t.id AS theme_id, t.name AS theme_name, t.description AS theme_description,
                       t.thumbnail AS theme_thumbnail,
                       s.id AS store_id, s.name AS store_name
                FROM theme t
                JOIN store s ON t.store_id = s.id
                """;
        return jdbcTemplate.query(sql, themeRowMapper());
    }

    public List<Long> findNotAvailableTimes(Long id, LocalDate date) {
        String sql = "SELECT r.time_id FROM reservation r " +
                "JOIN reservation_time rt ON r.time_id = rt.id " +
                "WHERE r.theme_id = ? AND r.date = ?";


        return jdbcTemplate.query(sql, (rs, rowNum) ->
                rs.getLong("time_id"),
                id, date);
    }

    public List<Theme> findPopularThemes(LocalDate startDate, LocalDate endDate, int limit) {
        String sql = """
                SELECT t.id AS theme_id, t.name AS theme_name, t.description AS theme_description,
                       t.thumbnail AS theme_thumbnail,
                       s.id AS store_id, s.name AS store_name
                FROM reservation r
                JOIN theme t ON r.theme_id = t.id
                JOIN store s ON t.store_id = s.id
                WHERE r.date BETWEEN ? AND ?
                GROUP BY t.id, t.name, t.description, t.thumbnail, s.id, s.name
                ORDER BY count(r.theme_id) DESC, t.id ASC
                LIMIT ?
                """;

        return jdbcTemplate.query(sql, themeRowMapper(), startDate, endDate, limit);
    }

    private RowMapper<Theme> themeRowMapper() {
        return (rs, rowNum) -> {
            Store store = new Store(
                    rs.getLong("store_id"),
                    rs.getString("store_name")
            );
            return new Theme(
                    rs.getLong("theme_id"),
                    rs.getString("theme_name"),
                    rs.getString("theme_description"),
                    rs.getString("theme_thumbnail"),
                    store
            );
        };
    }
}
