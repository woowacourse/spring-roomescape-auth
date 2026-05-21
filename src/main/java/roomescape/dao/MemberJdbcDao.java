package roomescape.dao;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import roomescape.dao.row.MemberRow;
import roomescape.domain.vo.Role;

import java.util.List;
import java.util.Optional;

@Repository
public class MemberJdbcDao implements MemberDao {
    private static final RowMapper<MemberRow> ROW_MAPPER = (rs, rowNum) ->
            new MemberRow(
                    rs.getLong("member_id"),
                    rs.getString("member_name"),
                    rs.getString("member_password"),
                    rs.getString("member_role")
            );

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert memberInsert;

    public MemberJdbcDao(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.memberInsert = new SimpleJdbcInsert(jdbcTemplate.getJdbcTemplate())
                .withTableName("member")
                .usingGeneratedKeyColumns("id")
                .usingColumns("name", "password", "role");
    }

    @Override
    public List<MemberRow> findAll() {
        String sql = """
                SELECT 
                    id AS member_id, 
                    name AS member_name, 
                    password AS member_password,
                    role AS member_role
                FROM member
                """;
        return jdbcTemplate.query(sql, ROW_MAPPER);
    }

    @Override
    public Optional<MemberRow> findById(Long id) {
        String sql = """
                SELECT 
                    id AS member_id, 
                    name AS member_name,
                    password AS member_password,
                    role AS member_role
                FROM member
                WHERE id = :id
                """;
        SqlParameterSource params = new MapSqlParameterSource("id", id);
        return jdbcTemplate.query(sql, params, ROW_MAPPER).stream().findFirst();
    }

    @Override
    public Optional<MemberRow> findByName(String name) {
        String sql = """
                SELECT
                    id AS member_id,
                    name AS member_name, 
                    password AS member_password,
                    role AS member_role
                FROM member
                WHERE name = :name
                """;
        SqlParameterSource params = new MapSqlParameterSource("name", name);
        return jdbcTemplate.query(sql, params, ROW_MAPPER).stream().findFirst();
    }

    @Override
    public MemberRow create(MemberRow memberRow) {
        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("name", memberRow.name())
                .addValue("password", memberRow.password())
                .addValue("role", memberRow.role());

        Long id = memberInsert.executeAndReturnKey(params).longValue();
        return new MemberRow(id, memberRow.name(), memberRow.password(), memberRow.role());
    }

    @Override
    public int delete(Long id) {
        String sql = """
                DELETE FROM member
                WHERE id = :id
                """;
        SqlParameterSource params = new MapSqlParameterSource("id", id);
        return jdbcTemplate.update(sql, params);
    }

    @Override
    public boolean existsById(Long id) {
        String sql = """
                SELECT EXISTS(SELECT 1 FROM member WHERE id = :id)
                """;
        SqlParameterSource params = new MapSqlParameterSource("id", id);
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, params, Boolean.class));
    }

    @Override
    public int updateRole(Long id, String role) {
        String sql = """
                UPDATE member
                SET role = :role
                WHERE id = :id
                """;
        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("role", role);
        return jdbcTemplate.update(sql, params);
    }

    @Override
    public boolean existsByName(String name) {
        String sql = """
                SELECT EXISTS(SELECT 1 FROM member WHERE name = :name)
                """;
        SqlParameterSource params = new MapSqlParameterSource("name", name);
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, params, Boolean.class));
    }
}
