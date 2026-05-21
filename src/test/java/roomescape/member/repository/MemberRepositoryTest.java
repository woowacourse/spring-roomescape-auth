package roomescape.member.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import roomescape.member.domain.Member;
import roomescape.member.domain.Role;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@Import(MemberRepository.class)
class MemberRepositoryTest {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    MemberRepository memberRepository;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM reservation");
        jdbcTemplate.update("DELETE FROM member");
        jdbcTemplate.update("DELETE FROM theme");
        jdbcTemplate.update("DELETE FROM store");
        jdbcTemplate.update("ALTER TABLE reservation ALTER COLUMN id RESTART WITH 1");
        jdbcTemplate.update("ALTER TABLE store ALTER COLUMN id RESTART WITH 1");
        jdbcTemplate.update("INSERT INTO store (name) VALUES ('강남점')");
        jdbcTemplate.update(
                "INSERT INTO member (email, password, name, role, store_id) VALUES (?, ?, ?, ?, ?)",
                "dleck28@test.com", "1234", "어셔", "NORMAL", null);
    }

    @Test
    void 이메일로_회원을_조회한다() {
        Optional<Member> result = memberRepository.findByEmail("dleck28@test.com");

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("어셔");
        assertThat(result.get().getRole()).isEqualTo(Role.NORMAL);
    }

    @Test
    void 존재하지_않는_이메일이면_빈값을_반환한다() {
        Optional<Member> result = memberRepository.findByEmail("none@test.com");

        assertThat(result).isEmpty();
    }

    @Test
    void id로_회원을_조회한다() {
        Long savedId = jdbcTemplate.queryForObject(
                "SELECT id FROM member WHERE email = ?",
                Long.class, "dleck28@test.com");

        Optional<Member> result = memberRepository.findById(savedId);

        assertThat(result).isPresent();
    }

    @Test
    void 멤버_도메인으로_회원_정보를_저장한다() {
        // given
        Member member = new Member(null, "어셔", "dleck288@gmail.com", "1234", Role.NORMAL, null);

        // when
        Optional<Member> savedMember = memberRepository.save(member);

        // then
        assertThat(savedMember).isPresent();
        assertThat(savedMember.get().getEmail()).isEqualTo("dleck288@gmail.com");
        assertThat(savedMember.get().getPassword()).isEqualTo("1234");
        assertThat(savedMember.get().getName()).isEqualTo("어셔");
        assertThat(savedMember.get().getRole()).isEqualTo(Role.NORMAL);
    }
}
