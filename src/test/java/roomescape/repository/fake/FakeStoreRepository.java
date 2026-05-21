package roomescape.repository.fake;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import roomescape.domain.Store;
import roomescape.repository.StoreRepository;

public class FakeStoreRepository implements StoreRepository {

    private final Map<Long, Store> store = new HashMap<>();
    private long nextId = 1L;

    public long save(Store value) {
        long id = nextId++;
        store.put(id, value.withId(id));
        return id;
    }

    @Override
    public Optional<Store> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }
}