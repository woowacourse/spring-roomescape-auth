package roomescape.repository;

import java.util.Optional;
import roomescape.domain.Store;

public interface StoreRepository {

    Optional<Store> findById(Long id);
}