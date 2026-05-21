package roomescape.member.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import roomescape.member.domain.Member;
import roomescape.member.domain.Role;

import java.sql.PreparedStatement;
import java.sql.Types;
import java.util.Optional;

@Repository
public class MemberRepository {

    private final JdbcTemplate jdbcTemplate;

    public MemberRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<Member> findByEmail(String email) {
        String sql = "SELECT id, email, password, name, role, store_id " +
                "FROM member " +
                "WHERE email = ?";
        return jdbcTemplate.query(sql, memberRowMapper(), email)
                .stream()
                .findFirst();
    }

    public Optional<Member> findById(Long id) {
        String sql = "SELECT id, email, password, name, role, store_id " +
                "FROM member " +
                "WHERE id = ?";
        return jdbcTemplate.query(sql, memberRowMapper(), id)
                .stream()
                .findFirst();
    }

    public Optional<Member> save(Member member) {
        String sql = "INSERT INTO member (email, password, name, role, store_id) " +
                "VALUES (?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, member.getEmail());
            ps.setString(2, member.getPassword());
            ps.setString(3, member.getName());
            ps.setString(4, member.getRole().name());
            if (member.getStoreId() == null) {
                ps.setNull(5, Types.BIGINT);
            } else {
                ps.setLong(5, member.getStoreId());
            }
            return ps;
        }, keyHolder);

        long id = keyHolder.getKey().longValue();
        return findById(id);
    }

    private RowMapper<Member> memberRowMapper() {
        return (rs, rowNum) -> new Member(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("password"),
                Role.valueOf(rs.getString("role")),
                rs.getObject("store_id", Long.class)
        );
    }
}
