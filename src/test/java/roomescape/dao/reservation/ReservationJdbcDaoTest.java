package roomescape.dao.reservation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import roomescape.dao.MemberDao;
import roomescape.dao.MemberJdbcDao;
import roomescape.dao.ReservationDao;
import roomescape.dao.ReservationJdbcDao;
import roomescape.dao.StoreDao;
import roomescape.dao.StoreJdbcDao;
import roomescape.dao.ThemeDao;
import roomescape.dao.ThemeJdbcDao;
import roomescape.dao.TimeDao;
import roomescape.dao.TimeJdbcDao;
import roomescape.dao.row.MemberRow;
import roomescape.dao.row.StoreRow;
import roomescape.domain.Member;

@JdbcTest
@Import({
        ReservationJdbcDao.class,
        TimeJdbcDao.class,
        ThemeJdbcDao.class,
        StoreJdbcDao.class,
        MemberJdbcDao.class
})
@ActiveProfiles("test")
class ReservationJdbcDaoTest extends ReservationDaoContract {

    @Autowired
    private TimeDao timeDao;
    @Autowired
    private ThemeDao themeDao;
    @Autowired
    private ReservationDao reservationDao;
    @Autowired
    private StoreDao storeDao;
    @Autowired
    private MemberDao memberDao;
    @Autowired
    private JdbcTemplate jdbc;

    private int storeCount = 0;

    @Override
    void clearTime() {
        jdbc.execute("DELETE FROM times");
    }

    @Override
    void clearTheme() {
        jdbc.execute("DELETE FROM themes");
    }

    @Override
    void clearReservation() {
        jdbc.execute("DELETE FROM reservations");
    }

    @Override
    void clearStore() {
        storeCount = 0;
        jdbc.execute("DELETE FROM store");
    }

    @Override
    void clearMember() {
        jdbc.execute("DELETE FROM member");
    }

    @Override
    ReservationDao reservationDao() {
        return reservationDao;
    }

    @Override
    TimeDao timeDao() {
        return timeDao;
    }

    @Override
    ThemeDao themeDao() {
        return themeDao;
    }

    @Override
    StoreDao storeDao() {
        return storeDao;
    }

    @Override
    StoreRow savedStore() {
        storeCount++;
        MemberRow manager = memberDao.create(MemberRow.from(Member.create("manager" + storeCount, "Manager1234!")));
        return storeDao.create(new StoreRow(null, "테스트점" + storeCount, manager));
    }
}
