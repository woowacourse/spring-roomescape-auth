package roomescape.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import roomescape.domain.Member;

@Repository
public class JdbcMemberRepository implements MemberRepository {

    private final SimpleJdbcInsert simpleJdbcInsert;
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcMemberRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate.getDataSource());
        this.simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("member")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Optional<Member> findByMemberId(String memberId) {
        String sql = "SELECT id, member_id, name, password FROM member WHERE member_id = :member_id";
        Map<String, Object> params = Map.of("member_id", memberId);

        return jdbcTemplate.query(sql, params, getMemberRowMapper())
                .stream()
                .findFirst();
    }

    private static RowMapper<Member> getMemberRowMapper() {
        return (resultSet, rowNum) -> Member.of(
                resultSet.getLong("id"),
                resultSet.getString("member_id"),
                resultSet.getString("name"),
                resultSet.getString("password")
        );
    }
}
