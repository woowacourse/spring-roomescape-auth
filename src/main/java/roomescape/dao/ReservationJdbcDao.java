package roomescape.dao;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import roomescape.dao.row.MemberRow;
import roomescape.dao.row.ReservationRow;
import roomescape.dao.row.StoreRow;
import roomescape.dao.row.ThemeRow;
import roomescape.dao.row.TimeRow;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class ReservationJdbcDao implements ReservationDao {

    private static final RowMapper<ReservationRow> ROW_MAPPER = (rs, rowNum) ->
            new ReservationRow(
                    rs.getLong("reservation_id"),
                    rs.getString("reservation_name"),
                    rs.getDate("reservation_date").toLocalDate(),
                    new TimeRow(
                            rs.getLong("time_id"),
                            rs.getTime("time_start_at").toLocalTime()
                    ),
                    new ThemeRow(
                            rs.getLong("theme_id"),
                            rs.getString("theme_name"),
                            rs.getString("theme_thumbnail_url"),
                            rs.getString("theme_description")
                    ),
                    new StoreRow(
                            rs.getLong("store_id"),
                            rs.getString("store_name"),
                            new MemberRow(
                                    rs.getLong("member_id"),
                                    rs.getString("member_name"),
                                    rs.getString("member_password"),
                                    rs.getString("member_role")
                            )
                    )
            );

    private static final String SELECT_SQL = """
            SELECT
                r.id        AS reservation_id,
                r.name      AS reservation_name,
                r.date      AS reservation_date,
                t.id        AS time_id,
                t.start_at  AS time_start_at,
                th.id       AS theme_id,
                th.name     AS theme_name,
                th.thumbnail_url AS theme_thumbnail_url,
                th.description   AS theme_description,
                s.id        AS store_id,
                s.name      AS store_name,
                m.id        AS member_id,
                m.name      AS member_name,
                m.password  AS member_password,
                m.role      AS member_role
            FROM reservations r
            INNER JOIN times t ON r.time_id = t.id
            INNER JOIN themes th ON r.theme_id = th.id
            INNER JOIN store s ON r.store_id = s.id
            INNER JOIN member m ON s.member_id = m.id
            """;

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert reservationInsert;

    public ReservationJdbcDao(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.reservationInsert = new SimpleJdbcInsert(jdbcTemplate.getJdbcTemplate())
                .withTableName("reservations")
                .usingGeneratedKeyColumns("id")
                .usingColumns("name", "date", "time_id", "theme_id", "store_id");
    }

    @Override
    public List<ReservationRow> findAll() {
        return jdbcTemplate.query(SELECT_SQL, ROW_MAPPER);
    }

    @Override
    public Optional<ReservationRow> findById(Long id) {
        String sql = SELECT_SQL + "WHERE r.id = :id";
        SqlParameterSource params = new MapSqlParameterSource("id", id);
        return jdbcTemplate.query(sql, params, ROW_MAPPER).stream().findFirst();
    }

    @Override
    public ReservationRow create(ReservationRow reservation) {
        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("name", reservation.name())
                .addValue("date", reservation.date())
                .addValue("time_id", reservation.timeRow().id())
                .addValue("theme_id", reservation.themeRow().id())
                .addValue("store_id", reservation.storeRow().id());

        Long id = reservationInsert.executeAndReturnKey(params).longValue();
        return new ReservationRow(id, reservation.name(), reservation.date(),
                reservation.timeRow(), reservation.themeRow(), reservation.storeRow());
    }

    @Override
    public int delete(Long id) {
        String sql = "DELETE FROM reservations WHERE id = :id";
        SqlParameterSource params = new MapSqlParameterSource("id", id);
        return jdbcTemplate.update(sql, params);
    }

    @Override
    public boolean existsById(Long id) {
        String sql = "SELECT EXISTS(SELECT 1 FROM reservations WHERE id = :id)";
        SqlParameterSource params = new MapSqlParameterSource("id", id);
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, params, Boolean.class));
    }

    @Override
    public boolean existsByThemeIdAndTimeIdAndStoreIdAndDate(Long themeId, Long timeId, Long storeId, LocalDate date) {
        String sql = """
                SELECT EXISTS(
                    SELECT 1 FROM reservations
                    WHERE theme_id = :theme_id AND time_id = :time_id
                    AND store_id = :store_id AND date = :date
                )
                """;
        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("theme_id", themeId)
                .addValue("time_id", timeId)
                .addValue("store_id", storeId)
                .addValue("date", date);
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, params, Boolean.class));
    }

    @Override
    public boolean existsByThemeIdAndTimeIdAndStoreIdAndDateAndIdNot(Long themeId, Long timeId, Long storeId, LocalDate date, Long id) {
        String sql = """
                SELECT EXISTS(
                    SELECT 1 FROM reservations
                    WHERE theme_id = :theme_id AND time_id = :time_id
                    AND store_id = :store_id AND date = :date AND id <> :id
                )
                """;
        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("theme_id", themeId)
                .addValue("time_id", timeId)
                .addValue("store_id", storeId)
                .addValue("date", date)
                .addValue("id", id);
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, params, Boolean.class));
    }

    @Override
    public boolean existsByThemeId(Long themeId) {
        String sql = "SELECT EXISTS(SELECT 1 FROM reservations WHERE theme_id = :theme_id)";
        SqlParameterSource params = new MapSqlParameterSource("theme_id", themeId);
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, params, Boolean.class));
    }

    @Override
    public boolean existsByTimeId(Long timeId) {
        String sql = "SELECT EXISTS(SELECT 1 FROM reservations WHERE time_id = :time_id)";
        SqlParameterSource params = new MapSqlParameterSource("time_id", timeId);
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, params, Boolean.class));
    }

    @Override
    public boolean existsByStoreId(Long storeId) {
        String sql = "SELECT EXISTS(SELECT 1 FROM reservations WHERE store_id = :store_id)";
        SqlParameterSource params = new MapSqlParameterSource("store_id", storeId);
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, params, Boolean.class));
    }

    @Override
    public ReservationRow update(ReservationRow reservation) {
        String sql = """
                UPDATE reservations
                SET name = :name, date = :date,
                    time_id = :time_id, theme_id = :theme_id, store_id = :store_id
                WHERE id = :id
                """;
        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("name", reservation.name())
                .addValue("date", reservation.date())
                .addValue("time_id", reservation.timeRow().id())
                .addValue("theme_id", reservation.themeRow().id())
                .addValue("store_id", reservation.storeRow().id())
                .addValue("id", reservation.id());
        jdbcTemplate.update(sql, params);
        return reservation;
    }

    @Override
    public Optional<ReservationRow> findByIdAndName(Long id, String name) {
        String sql = SELECT_SQL + "WHERE r.id = :id AND r.name = :name";
        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("name", name);
        return jdbcTemplate.query(sql, params, ROW_MAPPER).stream().findFirst();
    }

    @Override
    public List<ReservationRow> findByName(String name) {
        String sql = SELECT_SQL + "WHERE r.name = :name";
        SqlParameterSource params = new MapSqlParameterSource("name", name);
        return jdbcTemplate.query(sql, params, ROW_MAPPER);
    }
}
