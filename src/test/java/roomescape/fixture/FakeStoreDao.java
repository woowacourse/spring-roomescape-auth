package roomescape.fixture;

import roomescape.dao.StoreDao;
import roomescape.dao.row.StoreRow;

import java.util.List;
import java.util.Optional;

import static roomescape.fixture.FakeDatabase.generateStoreId;
import static roomescape.fixture.FakeDatabase.stores;

public class FakeStoreDao implements StoreDao {

    @Override
    public List<StoreRow> findAll() {
        return List.copyOf(stores.values());
    }

    @Override
    public Optional<StoreRow> findById(Long id) {
        return Optional.ofNullable(stores.get(id));
    }

    @Override
    public StoreRow create(StoreRow storeRow) {
        Long id = generateStoreId();
        StoreRow saved = new StoreRow(id, storeRow.name(), storeRow.memberRow());
        stores.put(id, saved);
        return saved;
    }

    @Override
    public int delete(Long id) {
        StoreRow removed = stores.remove(id);
        return removed == null ? 0 : 1;
    }

    @Override
    public boolean existsById(Long id) {
        return stores.containsKey(id);
    }
}
