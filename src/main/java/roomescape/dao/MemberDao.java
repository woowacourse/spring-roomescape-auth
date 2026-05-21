package roomescape.dao;

import roomescape.dao.row.MemberRow;

import java.util.Optional;

public interface MemberDao extends CommonDao<MemberRow> {
    Optional<MemberRow> findByName(String name);
    boolean existsByName(String name);
    int updateRole(Long id, String role);
}
