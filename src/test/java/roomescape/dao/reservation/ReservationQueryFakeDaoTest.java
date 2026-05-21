package roomescape.dao.reservation;

import roomescape.dao.ReservationDao;
import roomescape.dao.ReservationQueryDao;
import roomescape.dao.StoreDao;
import roomescape.dao.ThemeDao;
import roomescape.dao.TimeDao;
import roomescape.dao.row.MemberRow;
import roomescape.dao.row.StoreRow;
import roomescape.fixture.FakeDatabase;
import roomescape.fixture.FakeMemberDao;
import roomescape.fixture.FakeReservationDao;
import roomescape.fixture.FakeReservationQueryDao;
import roomescape.fixture.FakeStoreDao;
import roomescape.fixture.FakeThemeDao;
import roomescape.fixture.FakeTimeDao;

public class ReservationQueryFakeDaoTest extends ReservationQueryDaoContract {

    private final FakeTimeDao timeDao = new FakeTimeDao();
    private final FakeThemeDao themeDao = new FakeThemeDao();
    private final FakeReservationDao reservationDao = new FakeReservationDao();
    private final FakeReservationQueryDao reservationQueryDao = new FakeReservationQueryDao();
    private final FakeMemberDao memberDao = new FakeMemberDao();
    private final FakeStoreDao storeDao = new FakeStoreDao();
    private int storeCount = 0;

    @Override
    void clearTime() {
        FakeDatabase.clearTime();
    }

    @Override
    void clearTheme() {
        FakeDatabase.clearTheme();
    }

    @Override
    void clearReservation() {
        FakeDatabase.clearReservation();
    }

    @Override
    void clearStore() {
        storeCount = 0;
        FakeDatabase.clearStore();
    }

    @Override
    void clearMember() {
        FakeDatabase.clearMember();
    }

    @Override
    ReservationQueryDao queryDao() {
        return reservationQueryDao;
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
    ReservationDao reservationDao() {
        return reservationDao;
    }

    @Override
    StoreDao storeDao() {
        return storeDao;
    }

    @Override
    StoreRow savedStore() {
        storeCount++;
        MemberRow manager = memberDao.create(new MemberRow(null, "manager" + storeCount, "Manager1234!", "manager"));
        return storeDao.create(new StoreRow(null, "테스트점" + storeCount, manager));
    }
}
