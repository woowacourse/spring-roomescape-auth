package roomescape.dao.store;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import roomescape.dao.StoreDao;
import roomescape.dao.row.MemberRow;
import roomescape.dao.row.StoreRow;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public abstract class StoreDaoContract {

    static final Long NOT_EXISTS_ID = Long.MAX_VALUE;

    @BeforeEach
    void cleanUp() {
        clear();
    }

    abstract StoreDao dao();

    abstract void clear();

    abstract MemberRow savedManager();

    private StoreRow storeRow(String name) {
        return new StoreRow(null, name, savedManager());
    }

    @Nested
    @DisplayName("create는 ")
    class Create {

        @Test
        void 저장_후_ID가_채워진_객체를_반환한다() {
            StoreRow saved = dao().create(storeRow("강남점"));

            assertThat(saved.id()).isNotNull();
            assertThat(saved.name()).isEqualTo("강남점");
        }
    }

    @Nested
    @DisplayName("findById는 ")
    class FindById {

        @Test
        void 존재하면_Optional로_감싸_반환한다() {
            StoreRow saved = dao().create(storeRow("강남점"));

            Optional<StoreRow> found = dao().findById(saved.id());

            assertThat(found).isPresent();
            assertThat(found.get().name()).isEqualTo("강남점");
        }

        @Test
        void 존재하지_않으면_Optional_empty() {
            assertThat(dao().findById(NOT_EXISTS_ID)).isEmpty();
        }
    }

    @Nested
    @DisplayName("findAll은 ")
    class FindAll {

        @Test
        void 저장된_모든_매장을_반환한다() {
            dao().create(storeRow("강남점"));
            dao().create(storeRow("홍대점"));

            List<StoreRow> all = dao().findAll();

            assertThat(all).hasSize(2);
        }

        @Test
        void 비어있으면_빈_리스트() {
            assertThat(dao().findAll()).isEmpty();
        }
    }

    @Nested
    @DisplayName("delete는 ")
    class Delete {

        @Test
        void 존재하는_ID는_1을_반환하고_삭제한다() {
            StoreRow saved = dao().create(storeRow("강남점"));

            int affected = dao().delete(saved.id());

            assertThat(affected).isEqualTo(1);
            assertThat(dao().findById(saved.id())).isEmpty();
        }

        @Test
        void 존재하지_않는_ID는_0을_반환한다() {
            assertThat(dao().delete(NOT_EXISTS_ID)).isZero();
        }
    }

    @Nested
    @DisplayName("existsById는 ")
    class ExistsById {

        @Test
        void 저장된_ID는_true() {
            StoreRow saved = dao().create(storeRow("강남점"));

            assertThat(dao().existsById(saved.id())).isTrue();
        }

        @Test
        void 없는_ID는_false() {
            assertThat(dao().existsById(NOT_EXISTS_ID)).isFalse();
        }
    }
}
