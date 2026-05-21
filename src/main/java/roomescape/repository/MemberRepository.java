package roomescape.repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import roomescape.domain.Member;
import roomescape.domain.Store;

@Repository
public class MemberRepository {
    private static final RowMapper<Member> MEMBER_ROW_MAPPER = (rs, rowNum) -> {
        long storeId = rs.getLong("store_id");
        Store managedStore = rs.wasNull() ? null
                : Store.of(storeId, rs.getString("store_name"));
        return Member.of(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("password"),
                rs.getString("role"),
                managedStore);
    };

    private static final String SELECT_ALL = """
            SELECT m.id, m.name, m.email, m.password, m.role,
                   m.store_id,
                   s.name AS store_name
            FROM member m
            LEFT JOIN store s ON m.store_id = s.id
            """;

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    public MemberRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("member")
                .usingGeneratedKeyColumns("id");
    }

    public Member save(Member member) {
        Map<String, Object> params = new HashMap<>();
        params.put("name", member.getName());
        params.put("email", member.getEmail());
        params.put("password", member.getPassword());
        params.put("role", member.getRole().name());
        params.put("store_id", member.getManagedStore().map(Store::getId).orElse(null));
        long generatedKey = simpleJdbcInsert.executeAndReturnKey(params).longValue();
        return Member.of(generatedKey, member.getName(), member.getEmail(),
                member.getPassword(), member.getRole().name(),
                member.getManagedStore().orElse(null));
    }

    public Optional<Member> findById(long id) {
        String sql = SELECT_ALL + " WHERE m.id = ?";
        List<Member> result = jdbcTemplate.query(sql, MEMBER_ROW_MAPPER, id);
        return result.stream().findFirst();
    }

    public Optional<Member> findByEmail(String email) {
        String sql = SELECT_ALL + " WHERE m.email = ?";
        List<Member> result = jdbcTemplate.query(sql, MEMBER_ROW_MAPPER, email);
        return result.stream().findFirst();
    }
}
