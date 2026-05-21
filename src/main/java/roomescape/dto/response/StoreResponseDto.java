package roomescape.dto.response;

import roomescape.dao.row.StoreRow;
import roomescape.domain.Store;

public record StoreResponseDto(
        Long id,
        String name,
        Long managerId,
        String managerName
) {
    public static StoreResponseDto from(StoreRow row) {
        return new StoreResponseDto(row.id(), row.name(), row.memberRow().id(), row.memberRow().name());
    }

    public static StoreResponseDto from(Store store) {
        return new StoreResponseDto(
                store.getId(),
                store.getName(),
                store.getManager().getId(),
                store.getManager().getName().value()
        );
    }
}
