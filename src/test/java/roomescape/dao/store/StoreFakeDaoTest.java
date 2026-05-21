package roomescape.dao.store;

import roomescape.dao.StoreDao;
import roomescape.dao.row.MemberRow;
import roomescape.domain.Member;
import roomescape.fixture.FakeDatabase;
import roomescape.fixture.FakeMemberDao;
import roomescape.fixture.FakeStoreDao;

class StoreFakeDaoTest extends StoreDaoContract {
    private static int idx = 0;

    private final FakeMemberDao memberDao = new FakeMemberDao();
    private final FakeStoreDao storeDao = new FakeStoreDao();

    @Override
    StoreDao dao() {
        return storeDao;
    }

    @Override
    void clear() {
        FakeDatabase.clearStore();
        FakeDatabase.clearMember();
    }

    @Override
    MemberRow savedManager() {
        ++idx;
        return memberDao.create(MemberRow.from(Member.create("manager - " + idx, "Manager1234!")));
    }
}
