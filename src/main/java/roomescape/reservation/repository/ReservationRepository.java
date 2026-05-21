package roomescape.reservation.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import roomescape.member.domain.Member;
import roomescape.member.domain.Role;
import roomescape.reservation.domain.Reservation;
import roomescape.store.domain.Store;
import roomescape.theme.domain.Theme;
import roomescape.time.domain.ReservationTime;

import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public class ReservationRepository {

    private static final String SELECT_RESERVATION = """
            SELECT r.id          AS reservation_id,
                   r.date        AS reservation_date,
                   m.id          AS member_id,
                   m.email       AS member_email,
                   m.password    AS member_password,
                   m.name        AS member_name,
                   m.role        AS member_role,
                   m.store_id    AS member_store_id,
                   t.id          AS time_id,
                   t.start_at    AS time_start_at,
                   th.id         AS theme_id,
                   th.name       AS theme_name,
                   th.description AS theme_description,
                   th.thumbnail  AS theme_thumbnail,
                   s.id          AS store_id,
                   s.name        AS store_name
            FROM reservation r
            JOIN reservation_time t ON r.time_id = t.id
            JOIN theme th ON r.theme_id = th.id
            JOIN store s ON th.store_id = s.id
            JOIN member m ON r.member_id = m.id
            """;

    private final JdbcTemplate jdbcTemplate;

    public ReservationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Reservation> findAll() {
        return jdbcTemplate.query(SELECT_RESERVATION, reservationRowsMapper());
    }

    public Reservation save(Reservation reservation) {
        String sql = "INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setObject(1, reservation.getMember().getId());
            ps.setObject(2, reservation.getDate());
            ps.setObject(3, reservation.getTime().getId());
            ps.setObject(4, reservation.getTheme().getId());
            return ps;
        }, keyHolder);
        long id = keyHolder.getKey().longValue();
        return new Reservation(
                id,
                reservation.getMember(),
                reservation.getDate(),
                reservation.getTime(),
                reservation.getTheme());
    }

    public int deleteById(Long id) {
        String sql = "DELETE FROM reservation WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }

    public boolean existsByDateAndTimeIdAndThemeId(LocalDate date, Long timeId, Long themeId) {
        String sql = "SELECT COUNT(*) FROM reservation WHERE time_id = ? AND theme_id = ? AND date = ?";
        Integer row = jdbcTemplate.queryForObject(sql, Integer.class, timeId, themeId, date);
        return row != null && row > 0;
    }

    public boolean existsByTimeId(Long timeId) {
        String sql = "SELECT COUNT(*) FROM reservation WHERE time_id = ?";
        Integer row = jdbcTemplate.queryForObject(sql, Integer.class, timeId);
        return row != null && row > 0;
    }

    public boolean existsByThemeId(Long themeId) {
        String sql = "SELECT COUNT(*) FROM reservation WHERE theme_id = ?";
        Integer row = jdbcTemplate.queryForObject(sql, Integer.class, themeId);
        return row != null && row > 0;
    }

    public boolean existsById(Long id) {
        String sql = "SELECT COUNT(*) FROM reservation WHERE id = ?";
        Integer row = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return row != null && row > 0;
    }

    public Optional<Reservation> findById(Long id) {
        String sql = SELECT_RESERVATION + " WHERE r.id = ?";
        return jdbcTemplate.query(sql, reservationRowsMapper(), id)
                .stream()
                .findFirst();
    }

    public List<Reservation> findByMemberId(Long memberId) {
        String sql = SELECT_RESERVATION + " WHERE m.id = ?";
        return jdbcTemplate.query(sql, reservationRowsMapper(), memberId);
    }

    public List<Reservation> findByManagerStoreId(Long storeId) {
        String sql = SELECT_RESERVATION + " WHERE s.id = ?";
        return jdbcTemplate.query(sql, reservationRowsMapper(), storeId);
    }

    private RowMapper<Reservation> reservationRowsMapper() {
        return (rs, rowNum) -> {
            ReservationTime time = new ReservationTime(
                    rs.getLong("time_id"),
                    LocalTime.parse(rs.getString("time_start_at"))
            );

            Store store = new Store(
                    rs.getLong("store_id"),
                    rs.getString("store_name")
            );

            Theme theme = new Theme(
                    rs.getLong("theme_id"),
                    rs.getString("theme_name"),
                    rs.getString("theme_description"),
                    rs.getString("theme_thumbnail"),
                    store
            );

            Long memberStoreId = rs.getObject("member_store_id", Long.class);
            Member member = new Member(
                    rs.getLong("member_id"),
                    rs.getString("member_name"),
                    rs.getString("member_email"),
                    rs.getString("member_password"),
                    Role.valueOf(rs.getString("member_role")),
                    memberStoreId
            );

            return new Reservation(
                    rs.getLong("reservation_id"),
                    member,
                    LocalDate.parse(rs.getString("reservation_date")),
                    time,
                    theme
            );
        };
    }

    public int update(Long id, LocalDate date, Long timeId) {
        String sql = "UPDATE reservation " +
                "SET date = ?, time_id = ? " +
                "WHERE id = ?";

        return jdbcTemplate.update(sql, date, timeId, id);
    }
}
