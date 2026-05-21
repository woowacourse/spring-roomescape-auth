package roomescape.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import roomescape.common.exception.RestApiException;
import roomescape.common.exception.code.StoreErrorCode;
import roomescape.dao.MemberDao;
import roomescape.dao.StoreDao;
import roomescape.dao.row.MemberRow;
import roomescape.dao.row.StoreRow;
import roomescape.domain.Member;
import roomescape.domain.Store;
import roomescape.dto.request.StoreRequestDto;
import roomescape.dto.response.StoreResponseDto;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class StoreService {

    private final StoreDao storeDao;
    private final MemberDao memberDao;

    public StoreService(StoreDao storeDao, MemberDao memberDao) {
        this.storeDao = storeDao;
        this.memberDao = memberDao;
    }

    public List<StoreResponseDto> findAll() {
        return storeDao.findAll().stream()
                .map(StoreResponseDto::from)
                .toList();
    }

    public StoreResponseDto findById(Long id) {
        return storeDao.findById(id)
                .map(StoreResponseDto::from)
                .orElseThrow(() -> new RestApiException(StoreErrorCode.NOT_FOUND));
    }

    @Transactional
    public StoreResponseDto create(Member member, StoreRequestDto request) {
        member.requireAdmin();
        MemberRow managerRow = memberDao.findById(request.managerId())
                .orElseThrow(() -> new RestApiException(StoreErrorCode.MANAGER_NOT_FOUND));
        Store store = Store.create(request.name(), managerRow.toDomain());
        StoreRow saved = storeDao.create(StoreRow.from(store));
        return StoreResponseDto.from(saved);
    }

    @Transactional
    public void delete(Member member, Long id) {
        member.requireAdmin();
        if (!storeDao.existsById(id)) {
            throw new RestApiException(StoreErrorCode.NOT_FOUND);
        }
        storeDao.delete(id);
    }
}
