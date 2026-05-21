package roomescape.dao;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import roomescape.dao.row.MemberRow;
import roomescape.dao.row.StoreRow;

import java.util.List;
import java.util.Optional;

@Repository
public class StoreJdbcDao implements StoreDao {

    private static final RowMapper<StoreRow> ROW_MAPPER = (rs, rowNum) -> new StoreRow(
            rs.getLong("store_id"),
            rs.getString("store_name"),
            new MemberRow(
                    rs.getLong("member_id"),
                    rs.getString("member_name"),
                    rs.getString("member_password"),
                    rs.getString("member_role")
            )
    );

    private static final String SELECT_SQL = """
            SELECT
                s.id       AS store_id,
                s.name     AS store_name,
                m.id       AS member_id,
                m.name     AS member_name,
                m.password AS member_password,
                m.role     AS member_role
            FROM store s
            JOIN member m ON s.member_id = m.id
            """;

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert storeInsert;

    public StoreJdbcDao(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.storeInsert = new SimpleJdbcInsert(jdbcTemplate.getJdbcTemplate())
                .withTableName("store")
                .usingGeneratedKeyColumns("id")
                .usingColumns("name", "member_id");
    }

    @Override
    public List<StoreRow> findAll() {
        return jdbcTemplate.query(SELECT_SQL, ROW_MAPPER);
    }

    @Override
    public Optional<StoreRow> findById(Long id) {
        String sql = SELECT_SQL + "WHERE s.id = :id";
        SqlParameterSource params = new MapSqlParameterSource("id", id);
        return jdbcTemplate.query(sql, params, ROW_MAPPER).stream().findFirst();
    }

    @Override
    public StoreRow create(StoreRow storeRow) {
        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("name", storeRow.name())
                .addValue("member_id", storeRow.memberRow().id());
        Long id = storeInsert.executeAndReturnKey(params).longValue();
        return new StoreRow(id, storeRow.name(), storeRow.memberRow());
    }

    @Override
    public int delete(Long id) {
        String sql = "DELETE FROM store WHERE id = :id";
        SqlParameterSource params = new MapSqlParameterSource("id", id);
        return jdbcTemplate.update(sql, params);
    }

    @Override
    public boolean existsById(Long id) {
        String sql = "SELECT EXISTS(SELECT 1 FROM store WHERE id = :id)";
        SqlParameterSource params = new MapSqlParameterSource("id", id);
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, params, Boolean.class));
    }
}
