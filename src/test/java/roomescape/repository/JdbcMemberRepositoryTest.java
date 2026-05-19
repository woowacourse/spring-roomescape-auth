package roomescape.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import roomescape.domain.Member;

@JdbcTest
@Import(JdbcMemberRepository.class)
@Sql(scripts = "/schema.sql")
class JdbcMemberRepositoryTest {

    @Autowired
    private JdbcMemberRepository memberRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("회원을 저장하면 id가 채번되어 반환된다")
    void save() {
        Member saved = memberRepository.save(
                new Member(null, "카프카", "kafka@roomescape.com", "password"));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getEmail()).isEqualTo("kafka@roomescape.com");
    }

    @Test
    @DisplayName("id로 회원을 조회한다")
    void findById() {
        long id = insertMember("카프카", "kafka@roomescape.com", "password");

        assertThat(memberRepository.findById(id)).isPresent();
        assertThat(memberRepository.findById(999L)).isEmpty();
    }

    @Test
    @DisplayName("이메일로 회원을 조회한다")
    void findByEmail() {
        insertMember("카프카", "kafka@roomescape.com", "password");

        assertThat(memberRepository.findByEmail("kafka@roomescape.com")).isPresent();
        assertThat(memberRepository.findByEmail("none@roomescape.com")).isEmpty();
    }

    @Test
    @DisplayName("조회한 회원의 비밀번호로 인증을 검증할 수 있다")
    void findByEmail_password() {
        insertMember("카프카", "kafka@roomescape.com", "password");

        Member member = memberRepository.findByEmail("kafka@roomescape.com").orElseThrow();

        assertThat(member.hasPassword("password")).isTrue();
        assertThat(member.hasPassword("wrong")).isFalse();
    }

    private long insertMember(String name, String email, String password) {
        jdbcTemplate.update(
                "INSERT INTO member (name, email, password) VALUES (?, ?, ?)",
                name, email, password
        );
        return jdbcTemplate.queryForObject("SELECT MAX(id) FROM member", Long.class);
    }
}