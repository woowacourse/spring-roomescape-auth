package roomescape.dao.member;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import roomescape.dao.MemberDao;
import roomescape.dao.MemberJdbcDao;

@JdbcTest
@Import(MemberJdbcDao.class)
@ActiveProfiles("test")
class MemberJdbcDaoTest extends MemberDaoContract {

    @Autowired
    private MemberDao memberDao;
    @Autowired
    private JdbcTemplate jdbc;

    @Override
    MemberDao dao() {
        return memberDao;
    }

    @Override
    void clear() {
        jdbc.execute("DELETE FROM member");
    }
}
