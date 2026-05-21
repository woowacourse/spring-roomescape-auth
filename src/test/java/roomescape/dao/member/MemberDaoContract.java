package roomescape.dao.member;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import roomescape.dao.MemberDao;
import roomescape.dao.row.MemberRow;
import roomescape.domain.Member;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public abstract class MemberDaoContract {

    static final Long NOT_EXISTS_ID = Long.MAX_VALUE;

    @BeforeEach
    void cleanUp() {
        clear();
    }

    abstract MemberDao dao();

    abstract void clear();

    private MemberRow memberRow(String name, String password) {
        return MemberRow.from(Member.create(name, password));
    }

    @Nested
    @DisplayName("create는 ")
    class Create {

        @Test
        void 저장_후_ID가_채워진_객체를_반환한다() {
            MemberRow member = memberRow("철수", "Password1!");

            MemberRow saved = dao().create(member);

            assertThat(saved.id()).isNotNull();
            assertThat(saved.name()).isEqualTo("철수");
        }

        @Test
        void 같은_name이면_DuplicateException() {
            MemberRow member = memberRow("철수", "Password1!");
            dao().create(member);

            assertThatThrownBy(() -> dao().create(member))
                    .isInstanceOf(DuplicateKeyException.class);
        }
    }

    @Nested
    @DisplayName("findById는 ")
    class FindById {

        @Test
        void 존재하면_Optional로_감싸_반환한다() {
            MemberRow saved = dao().create(memberRow("철수", "Password1!"));

            Optional<MemberRow> found = dao().findById(saved.id());

            assertThat(found).isPresent().get().isEqualTo(saved);
        }

        @Test
        void 존재하지_않으면_Optional_empty() {
            assertThat(dao().findById(NOT_EXISTS_ID)).isEmpty();
        }
    }

    @Nested
    @DisplayName("findByName은 ")
    class FindByName {

        @Test
        void 존재하면_Optional로_감싸_반환한다() {
            MemberRow saved = dao().create(memberRow("철수", "Password1!"));

            Optional<MemberRow> found = dao().findByName("철수");

            assertThat(found).isPresent().get().isEqualTo(saved);
        }

        @Test
        void 존재하지_않으면_Optional_empty() {
            assertThat(dao().findByName("없는사람")).isEmpty();
        }
    }

    @Nested
    @DisplayName("findAll은 ")
    class FindAll {

        @Test
        void 저장된_모든_멤버를_반환한다() {
            MemberRow saved1 = dao().create(memberRow("철수", "Password1!"));
            MemberRow saved2 = dao().create(memberRow("영희", "Password1!"));

            List<MemberRow> all = dao().findAll();

            assertThat(all).hasSize(2).contains(saved1, saved2);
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
            MemberRow saved = dao().create(memberRow("철수", "Password1!"));

            int affected = dao().delete(saved.id());

            assertThat(affected).isEqualTo(1);
            assertThat(dao().findById(saved.id())).isEmpty();
        }

        @Test
        void 존재하지_않는_ID는_0을_반환한다() {
            assertThat(dao().delete(NOT_EXISTS_ID)).isZero();
        }

        @Test
        void 삭제_후_같은_이름으로_재가입_가능() {
            MemberRow saved = dao().create(memberRow("철수", "Password1!"));
            dao().delete(saved.id());

            assertThatCode(() -> dao().create(memberRow("철수", "Password1!")))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("existsBy는 ")
    class ExistsBy {

        @Test
        void existsById_저장된_ID는_true() {
            MemberRow saved = dao().create(memberRow("철수", "Password1!"));

            assertThat(dao().existsById(saved.id())).isTrue();
        }

        @Test
        void existsById_없는_ID는_false() {
            assertThat(dao().existsById(NOT_EXISTS_ID)).isFalse();
        }

        @Test
        void existsByName_저장된_이름은_true() {
            dao().create(memberRow("철수", "Password1!"));

            assertThat(dao().existsByName("철수")).isTrue();
        }

        @Test
        void existsByName_없는_이름은_false() {
            assertThat(dao().existsByName("없는사람")).isFalse();
        }
    }
}
