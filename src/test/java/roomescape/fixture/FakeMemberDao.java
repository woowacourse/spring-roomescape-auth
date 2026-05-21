package roomescape.fixture;

import org.springframework.dao.DuplicateKeyException;
import roomescape.dao.MemberDao;
import roomescape.dao.row.MemberRow;

import java.util.List;
import java.util.Optional;

import static roomescape.fixture.FakeDatabase.generateMemberId;
import static roomescape.fixture.FakeDatabase.members;

public class FakeMemberDao implements MemberDao {

    @Override
    public List<MemberRow> findAll() {
        return List.copyOf(members.values());
    }

    @Override
    public Optional<MemberRow> findById(Long id) {
        return Optional.ofNullable(members.get(id));
    }

    @Override
    public Optional<MemberRow> findByName(String name) {
        return members.values().stream()
                .filter(m -> m.name().equals(name))
                .findFirst();
    }

    @Override
    public MemberRow create(MemberRow memberRow) {
        if (existsByName(memberRow.name())) {
            throw new DuplicateKeyException("uk_member_name");
        }
        Long id = generateMemberId();
        MemberRow saved = new MemberRow(id, memberRow.name(), memberRow.password(), memberRow.role());
        members.put(id, saved);
        return saved;
    }

    @Override
    public int delete(Long id) {
        MemberRow removed = members.remove(id);
        return removed == null ? 0 : 1;
    }

    @Override
    public boolean existsById(Long id) {
        return members.containsKey(id);
    }

    @Override
    public int updateRole(Long id, String role) {
        MemberRow existing = members.get(id);
        if (existing == null) {
            return 0;
        }
        members.put(id, new MemberRow(existing.id(), existing.name(), existing.password(), role));
        return 1;
    }

    @Override
    public boolean existsByName(String name) {
        return members.values().stream()
                .anyMatch(m -> m.name().equals(name));
    }
}
