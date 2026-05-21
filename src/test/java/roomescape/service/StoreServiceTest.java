package roomescape.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import roomescape.common.exception.RestApiException;
import roomescape.dao.row.MemberRow;
import roomescape.domain.Member;
import roomescape.dto.request.StoreRequestDto;
import roomescape.dto.response.StoreResponseDto;
import roomescape.fixture.FakeDatabase;
import roomescape.fixture.FakeMemberDao;
import roomescape.fixture.FakeStoreDao;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StoreServiceTest {

    private static final Long NOT_EXISTS_ID = Long.MAX_VALUE;

    private StoreService storeService;
    private FakeMemberDao memberDao;

    @BeforeEach
    void setUp() {
        FakeDatabase.clearAll();
        memberDao = new FakeMemberDao();
        storeService = new StoreService(new FakeStoreDao(), memberDao);
    }

    private MemberRow savedManager() {
        return memberDao.create(MemberRow.from(Member.create("manager", "Manager1234!")));
    }

    private StoreResponseDto givenStore(String name, Long managerId) {
        return storeService.create(new StoreRequestDto(name, managerId));
    }

    @Test
    void 존재하지_않는_매장을_조회하면_예외_처리한다() {
        assertThatThrownBy(() -> storeService.findById(NOT_EXISTS_ID))
                .isInstanceOf(RestApiException.class);
    }

    @Nested
    @DisplayName("매장을 생성할 때: ")
    class Create {

        @Test
        void 정상_요청이면_매장이_생성된다() {
            MemberRow manager = savedManager();

            StoreResponseDto response = storeService.create(new StoreRequestDto("강남점", manager.id()));

            assertThat(response.id()).isNotNull();
            assertThat(response.name()).isEqualTo("강남점");
            assertThat(response.managerId()).isEqualTo(manager.id());
            assertThat(response.managerName()).isEqualTo("manager");
        }

        @Test
        void 존재하지_않는_매니저면_예외_처리한다() {
            assertThatThrownBy(() -> storeService.create(new StoreRequestDto("강남점", NOT_EXISTS_ID)))
                    .isInstanceOf(RestApiException.class);
        }
    }

    @Nested
    @DisplayName("매장을 삭제할 때: ")
    class Delete {

        @Test
        void 정상_요청이면_삭제된다() {
            MemberRow manager = savedManager();
            StoreResponseDto store = givenStore("강남점", manager.id());

            storeService.delete(store.id());

            assertThatThrownBy(() -> storeService.findById(store.id()))
                    .isInstanceOf(RestApiException.class);
        }

        @Test
        void 존재하지_않는_ID면_예외_처리한다() {
            assertThatThrownBy(() -> storeService.delete(NOT_EXISTS_ID))
                    .isInstanceOf(RestApiException.class);
        }
    }

    @Nested
    @DisplayName("매장 목록을 조회할 때: ")
    class FindAll {

        @Test
        void 저장된_모든_매장을_반환한다() {
            MemberRow manager = savedManager();
            givenStore("강남점", manager.id());
            givenStore("홍대점", manager.id());

            List<StoreResponseDto> all = storeService.findAll();

            assertThat(all).hasSize(2);
        }

        @Test
        void 비어있으면_빈_리스트를_반환한다() {
            assertThat(storeService.findAll()).isEmpty();
        }
    }
}
