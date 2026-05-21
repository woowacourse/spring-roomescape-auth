package roomescape.dao.store;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import roomescape.dao.MemberJdbcDao;
import roomescape.dao.StoreDao;
import roomescape.dao.StoreJdbcDao;
import roomescape.dao.row.MemberRow;
import roomescape.domain.Member;

@JdbcTest
@Import({StoreJdbcDao.class, MemberJdbcDao.class})
@ActiveProfiles("test")
class StoreJdbcDaoTest extends StoreDaoContract {

    private static int idx = 0;

    @Autowired
    private StoreDao storeDao;

    @Autowired
    private MemberJdbcDao memberDao;

    @Autowired
    private JdbcTemplate jdbc;

    @Override
    StoreDao dao() {
        return storeDao;
    }

    @Override
    void clear() {
        jdbc.execute("DELETE FROM store");
        jdbc.execute("DELETE FROM member");
    }

    @Override
    MemberRow savedManager() {
        idx++;
        return memberDao.create(MemberRow.from(Member.create("manager" + idx, "Manager1234!")));
    }
}
