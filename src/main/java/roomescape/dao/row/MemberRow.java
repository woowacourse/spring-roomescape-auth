package roomescape.dao.row;

import roomescape.domain.Member;

public record MemberRow(
        Long id,
        String name,
        String password,
        String role
)  implements DomainConvertible<Member> {

    public static MemberRow from(Member member) {
        return new MemberRow(
                member.getId(),
                member.getName().value(),
                member.getPassword().value(),
                member.getRole().getName()
        );
    }

    @Override
    public Member toDomain() {
        return Member.restore(id, name, password, role);
    }
}
