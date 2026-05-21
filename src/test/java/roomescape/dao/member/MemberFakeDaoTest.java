package roomescape.dao.member;

import roomescape.dao.MemberDao;
import roomescape.fixture.FakeDatabase;
import roomescape.fixture.FakeMemberDao;

class MemberFakeDaoTest extends MemberDaoContract {

    private final FakeMemberDao memberDao = new FakeMemberDao();

    @Override
    MemberDao dao() {
        return memberDao;
    }

    @Override
    void clear() {
        FakeDatabase.clearMember();
    }
}
