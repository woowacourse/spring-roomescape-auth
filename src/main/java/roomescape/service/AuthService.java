package roomescape.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import roomescape.common.exception.code.MemberErrorCode;
import roomescape.common.exception.RestApiException;
import roomescape.dao.MemberDao;
import roomescape.dao.row.MemberRow;
import roomescape.domain.Member;
import roomescape.domain.vo.Role;
import roomescape.dto.request.MemberRoleUpdateDto;
import roomescape.dto.response.MemberResponseDto;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AuthService {
    private final MemberDao memberDao;

    public AuthService(MemberDao memberDao) {
        this.memberDao = memberDao;
    }

    public List<MemberResponseDto> findAll(Member admin) {
        admin.requireAdmin();
        return memberDao.findAll().stream()
                .map(MemberResponseDto::from)
                .toList();
    }

    public void register(String name, String password) {
        if (memberDao.existsByName(name)) {
            throw new RestApiException(MemberErrorCode.DUPLICATE_NAME);
        }
        Member member = Member.create(name, password);
        MemberRow row = MemberRow.from(member);
        memberDao.create(row);
    }

    public Member login(String name, String password) {
        return memberDao.findByName(name)
                .filter(row -> row.password().equals(password))
                .map(MemberRow::toDomain)
                .orElseThrow(() -> new RestApiException(MemberErrorCode.INVALID_CREDENTIALS));
    }

    @Transactional
    public void updateRole(Long id, MemberRoleUpdateDto request) {
        if (!memberDao.existsById(id)) {
            throw new RestApiException(MemberErrorCode.NOT_FOUND);
        }
        Role role = Role.of(request.role());
        memberDao.updateRole(id, role.getName());
    }
}
