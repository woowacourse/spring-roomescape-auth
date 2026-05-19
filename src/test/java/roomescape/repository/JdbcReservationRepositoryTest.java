package roomescape.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import roomescape.domain.Member;
import roomescape.domain.Reservation;
import roomescape.domain.ReservationTime;
import roomescape.domain.Theme;

@JdbcTest
@Import(JdbcReservationRepository.class)
@Sql(scripts = "/schema.sql")
class JdbcReservationRepositoryTest {

    private static final LocalDate DATE = LocalDate.of(2099, 12, 31);

    @Autowired
    private JdbcReservationRepository reservationRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("예약을 저장하면 id가 채번되어 반환된다")
    void save() {
        Member member = insertMember("브라운", "brown@roomescape.com");
        ReservationTime time = insertTime(LocalTime.of(10, 0));
        Theme theme = insertTheme("무인도 탈출");

        Reservation saved = reservationRepository.save(
                new Reservation(null, member, DATE, time, theme));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getMember().getId()).isEqualTo(member.getId());
    }

    @Test
    @DisplayName("모든 예약을 조회한다")
    void findAll() {
        Member member = insertMember("브라운", "brown@roomescape.com");
        ReservationTime time = insertTime(LocalTime.of(10, 0));
        Theme theme = insertTheme("무인도 탈출");
        insertReservation(member, DATE, time, theme);
        insertReservation(member, DATE, time, theme);

        List<Reservation> reservations = reservationRepository.findAll();

        assertThat(reservations).hasSize(2);
    }

    @Test
    @DisplayName("회원 id로 예약을 조회한다")
    void findByMemberId() {
        Member brown = insertMember("브라운", "brown@roomescape.com");
        Member lisa = insertMember("리사", "lisa@roomescape.com");
        ReservationTime time = insertTime(LocalTime.of(10, 0));
        Theme theme = insertTheme("무인도 탈출");
        insertReservation(brown, DATE, time, theme);
        insertReservation(lisa, DATE, time, theme);

        List<Reservation> reservations = reservationRepository.findByMemberId(brown.getId());

        assertThat(reservations).hasSize(1);
        assertThat(reservations.get(0).getMember().getName()).isEqualTo("브라운");
    }

    @Test
    @DisplayName("id로 예약을 조회한다")
    void findById() {
        Member member = insertMember("브라운", "brown@roomescape.com");
        ReservationTime time = insertTime(LocalTime.of(10, 0));
        Theme theme = insertTheme("무인도 탈출");
        Reservation saved = insertReservation(member, DATE, time, theme);

        assertThat(reservationRepository.findById(saved.getId())).isPresent();
        assertThat(reservationRepository.findById(999L)).isEmpty();
    }

    @Test
    @DisplayName("예약을 수정한다")
    void update() {
        Member member = insertMember("브라운", "brown@roomescape.com");
        ReservationTime time = insertTime(LocalTime.of(10, 0));
        Theme theme = insertTheme("무인도 탈출");
        Reservation saved = insertReservation(member, DATE, time, theme);

        LocalDate newDate = LocalDate.of(2099, 1, 1);
        reservationRepository.update(
                new Reservation(saved.getId(), member, newDate, time, theme));

        Reservation updated = reservationRepository.findById(saved.getId()).orElseThrow();
        assertThat(updated.getDate()).isEqualTo(newDate);
    }

    @Test
    @DisplayName("id로 예약을 삭제한다")
    void deleteById() {
        Member member = insertMember("브라운", "brown@roomescape.com");
        ReservationTime time = insertTime(LocalTime.of(10, 0));
        Theme theme = insertTheme("무인도 탈출");
        Reservation saved = insertReservation(member, DATE, time, theme);

        reservationRepository.deleteById(saved.getId());

        assertThat(reservationRepository.findById(saved.getId())).isEmpty();
    }

    @Test
    @DisplayName("id 존재 여부를 확인한다")
    void existsById() {
        Member member = insertMember("브라운", "brown@roomescape.com");
        ReservationTime time = insertTime(LocalTime.of(10, 0));
        Theme theme = insertTheme("무인도 탈출");
        Reservation saved = insertReservation(member, DATE, time, theme);

        assertThat(reservationRepository.existsById(saved.getId())).isTrue();
        assertThat(reservationRepository.existsById(999L)).isFalse();
    }

    @Test
    @DisplayName("날짜+시간+테마 조합의 예약 존재 여부를 확인한다")
    void existsByDateAndTimeIdAndThemeId() {
        Member member = insertMember("브라운", "brown@roomescape.com");
        ReservationTime time = insertTime(LocalTime.of(10, 0));
        Theme theme = insertTheme("무인도 탈출");
        insertReservation(member, DATE, time, theme);

        assertThat(reservationRepository.existsByDateAndTimeIdAndThemeId(DATE, time.getId(), theme.getId()))
                .isTrue();
        assertThat(reservationRepository.existsByDateAndTimeIdAndThemeId(
                LocalDate.of(2099, 1, 1), time.getId(), theme.getId())).isFalse();
    }

    @Test
    @DisplayName("특정 예약을 제외한 날짜+시간+테마 조합의 예약 존재 여부를 확인한다")
    void existsByDateAndTimeIdAndThemeIdAndIdNot() {
        Member member = insertMember("브라운", "brown@roomescape.com");
        ReservationTime time = insertTime(LocalTime.of(10, 0));
        Theme theme = insertTheme("무인도 탈출");
        Reservation saved = insertReservation(member, DATE, time, theme);

        assertThat(reservationRepository.existsByDateAndTimeIdAndThemeIdAndIdNot(
                DATE, time.getId(), theme.getId(), saved.getId())).isFalse();
        assertThat(reservationRepository.existsByDateAndTimeIdAndThemeIdAndIdNot(
                DATE, time.getId(), theme.getId(), 999L)).isTrue();
    }

    @Test
    @DisplayName("시간을 사용하는 예약 존재 여부를 확인한다")
    void existsByTimeId() {
        Member member = insertMember("브라운", "brown@roomescape.com");
        ReservationTime time = insertTime(LocalTime.of(10, 0));
        Theme theme = insertTheme("무인도 탈출");
        insertReservation(member, DATE, time, theme);

        assertThat(reservationRepository.existsByTimeId(time.getId())).isTrue();
        assertThat(reservationRepository.existsByTimeId(999L)).isFalse();
    }

    @Test
    @DisplayName("테마를 사용하는 예약 존재 여부를 확인한다")
    void existsByThemeId() {
        Member member = insertMember("브라운", "brown@roomescape.com");
        ReservationTime time = insertTime(LocalTime.of(10, 0));
        Theme theme = insertTheme("무인도 탈출");
        insertReservation(member, DATE, time, theme);

        assertThat(reservationRepository.existsByThemeId(theme.getId())).isTrue();
        assertThat(reservationRepository.existsByThemeId(999L)).isFalse();
    }

    private Member insertMember(String name, String email) {
        jdbcTemplate.update(
                "INSERT INTO member (name, email, password) VALUES (?, ?, ?)",
                name, email, "password"
        );
        long id = jdbcTemplate.queryForObject("SELECT MAX(id) FROM member", Long.class);
        return new Member(id, name, email, "password");
    }

    private ReservationTime insertTime(LocalTime startAt) {
        jdbcTemplate.update("INSERT INTO reservation_time (start_at) VALUES (?)", startAt.toString());
        long id = jdbcTemplate.queryForObject("SELECT MAX(id) FROM reservation_time", Long.class);
        return new ReservationTime(id, startAt);
    }

    private Theme insertTheme(String name) {
        jdbcTemplate.update(
                "INSERT INTO theme (name, description, thumbnail_url) VALUES (?, ?, ?)",
                name, "설명", "https://example.com/thumb.jpg"
        );
        long id = jdbcTemplate.queryForObject("SELECT MAX(id) FROM theme", Long.class);
        return new Theme(id, name, "설명", "https://example.com/thumb.jpg");
    }

    private Reservation insertReservation(Member member, LocalDate date, ReservationTime time, Theme theme) {
        jdbcTemplate.update(
                "INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                member.getId(), date.toString(), time.getId(), theme.getId()
        );
        long id = jdbcTemplate.queryForObject("SELECT MAX(id) FROM reservation", Long.class);
        return new Reservation(id, member, date, time, theme);
    }
}
