package roomescape.domain;

import java.util.Objects;

public class Member {

    private final Long id;
    private final String memberId;
    private final String name;
    private final String password;

    public Member(Long id, String memberId, String name, String password) {
        this.id = id;
        this.memberId = memberId;
        this.name = name;
        this.password = password;
    }

    public static Member of(Long id, String memberId, String name, String password) {
        return new Member(id, memberId, name, password);
    }

    public Long getId() {
        return id;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Member member = (Member) o;

        return Objects.equals(id, member.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
