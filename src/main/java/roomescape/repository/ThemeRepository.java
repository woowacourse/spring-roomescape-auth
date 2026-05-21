package roomescape.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import roomescape.domain.Store;
import roomescape.domain.Theme;

@Repository
public class ThemeRepository {

    public static final RowMapper<Theme> THEME_ROW_MAPPER = (rs, rowNum) ->
            Theme.of(rs.getLong("id"),
                    Store.of(rs.getLong("store_id"), rs.getString("store_name")),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getString("thumbnail_url"));

    private static final String SELECT_ALL = """
            SELECT t.id, t.name, t.description, t.thumbnail_url,
                   s.id   AS store_id,
                   s.name AS store_name
            FROM theme t
            INNER JOIN store s ON t.store_id = s.id
            """;

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    public ThemeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("theme")
                .usingGeneratedKeyColumns("id");
    }

    public void deleteById(long themeId) {
        String sql = "DELETE FROM theme WHERE id = ?";
        jdbcTemplate.update(sql, themeId);
    }

    public Theme save(Theme theme) {
        Map<String, Object> params = Map.of(
                "store_id", theme.getStore().getId(),
                "name", theme.getName(),
                "description", theme.getDescription(),
                "thumbnail_url", theme.getThumbnailUrl()
        );
        long generatedKey = simpleJdbcInsert.executeAndReturnKey(params).longValue();
        return Theme.of(generatedKey, theme.getStore(), theme.getName(),
                theme.getDescription(), theme.getThumbnailUrl());
    }

    public Optional<Theme> findById(long themeId) {
        String sql = SELECT_ALL + " WHERE t.id = ?";
        List<Theme> result = jdbcTemplate.query(sql, THEME_ROW_MAPPER, themeId);
        return result.stream().findFirst();
    }

    public List<Theme> findAll() {
        return jdbcTemplate.query(SELECT_ALL, THEME_ROW_MAPPER);
    }

    public List<Theme> findFamous(long days, LocalDate date, long limit) {
        LocalDate startDate = date.minusDays(days);
        LocalDate endDate = date.minusDays(1);

        String sql = SELECT_ALL + """
                INNER JOIN (
                    SELECT theme_id, count(theme_id) AS cnt
                    FROM reservation
                    WHERE date BETWEEN ? AND ?
                    GROUP BY theme_id
                    ORDER BY count(theme_id) DESC, theme_id DESC
                    LIMIT ?
                ) AS topN ON t.id = topN.theme_id
                ORDER BY topN.cnt DESC, topN.theme_id DESC
                """;

        return jdbcTemplate.query(sql, THEME_ROW_MAPPER, startDate, endDate, limit);
    }
}
