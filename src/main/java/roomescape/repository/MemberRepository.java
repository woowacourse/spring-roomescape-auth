package roomescape.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import roomescape.domain.Member;

@Repository
public class MemberRepository {
    private static final RowMapper<Member> MEMBER_ROW_MAPPER = (rs, rowNum) -> Member.of(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("password"),
            rs.getString("role"));

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    public MemberRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("member")
                .usingGeneratedKeyColumns("id");
    }

    public Member save(Member member) {
        Map<String, Object> params = Map.of(
                "name", member.getName(),
                "email", member.getEmail(),
                "password", member.getPassword(),
                "role", member.getRole().name()
        );
        long generatedKey = simpleJdbcInsert.executeAndReturnKey(params).longValue();
        return Member.of(generatedKey, member.getName(), member.getEmail(),
                member.getPassword(), member.getRole().name());
    }

    public Optional<Member> findById(long id) {
        String sql = "SELECT id, name, email, password, role FROM member WHERE id = ?";
        List<Member> result = jdbcTemplate.query(sql, MEMBER_ROW_MAPPER, id);
        return result.stream().findFirst();
    }

    public Optional<Member> findByEmail(String email) {
        String sql = "SELECT id, name, email, password, role FROM member WHERE email = ?";
        List<Member> result = jdbcTemplate.query(sql, MEMBER_ROW_MAPPER, email);
        return result.stream().findFirst();
    }
}
