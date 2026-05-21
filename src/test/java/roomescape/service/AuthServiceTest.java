package roomescape.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import roomescape.common.exception.RestApiException;
import roomescape.dao.row.MemberRow;
import roomescape.domain.Member;
import roomescape.dto.request.MemberRoleUpdateDto;
import roomescape.fixture.FakeDatabase;
import roomescape.fixture.FakeMemberDao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuthServiceTest {

    private static final Long NOT_EXISTS_ID = Long.MAX_VALUE;

    private AuthService authService;
    private FakeMemberDao memberDao;

    @BeforeEach
    void setUp() {
        FakeDatabase.clearMember();
        memberDao = new FakeMemberDao();
        authService = new AuthService(memberDao);
    }

    private MemberRow savedMember() {
        return memberDao.create(MemberRow.from(Member.create("철수", "User1234!")));
    }

    @Nested
    @DisplayName("권한을 변경할 때: ")
    class UpdateRole {

        @Test
        void 정상_요청이면_권한이_변경된다() {
            MemberRow member = savedMember();

            authService.updateRole(member.id(), new MemberRoleUpdateDto("manager"));

            MemberRow updated = memberDao.findById(member.id()).orElseThrow();
            assertThat(updated.role()).isEqualTo("manager");
        }

        @Test
        void 존재하지_않는_회원이면_예외_처리한다() {
            assertThatThrownBy(() -> authService.updateRole(NOT_EXISTS_ID, new MemberRoleUpdateDto("manager")))
                    .isInstanceOf(RestApiException.class);
        }

        @Test
        void 유효하지_않은_role이면_예외_처리한다() {
            MemberRow member = savedMember();

            assertThatThrownBy(() -> authService.updateRole(member.id(), new MemberRoleUpdateDto("superadmin")))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }
}
