package roomescape.member.repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import roomescape.member.Member;

@Repository
public class JdbcMemberRepository implements MemberRepository {
    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Member> memberRowMapper = (resultSet, rowNum) -> new Member(
            resultSet.getLong("id"),
            resultSet.getString("email"),
            resultSet.getString("password"),
            resultSet.getString("name"),
            resultSet.getString("role")
    );

    public JdbcMemberRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    @Override
    public Member save(Member member) {
        String sql = "INSERT INTO member(email, password, name, role) VALUES (?,?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement psmt = con.prepareStatement(sql, new String[]{"id"});
            psmt.setString(1, member.getEmail());
            psmt.setString(2, member.getPassword());
            psmt.setString(3, member.getName());
            psmt.setString(4, member.getRole());
            return psmt;
        }, keyHolder);

        Long id = keyHolder.getKey().longValue();

        return new Member(id, member.getEmail(), member.getPassword(), member.getName(), member.getRole());
    }

    @Override
    public Optional<Member> findById(Long id) {
        String sql = "SELECT * FROM member WHERE id = ?";
        List<Member> member = jdbcTemplate.query(sql, memberRowMapper, id);
        return member.stream().findFirst();
    }

    @Override
    public Optional<Member> findByEmail(String email) {

        String sql = "SELECT * FROM member WHERE email = ?";
        List<Member> member = jdbcTemplate.query(sql, memberRowMapper, email);
        return member.stream().findFirst();
    }

    @Override
    public Optional<Member> findByName(String name) {
        String sql = "SELECT * FROM member WHERE name = ?";
        List<Member> member = jdbcTemplate.query(sql, memberRowMapper, name);
        return member.stream().findFirst();
    }
}
