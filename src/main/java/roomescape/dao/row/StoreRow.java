package roomescape.dao.row;

import roomescape.domain.Store;

public record StoreRow(
        Long id,
        String name,
        MemberRow memberRow
) implements DomainConvertible<Store> {

    public static StoreRow from(Store store) {
        return new StoreRow(
                store.getId(),
                store.getName(),
                MemberRow.from(store.getManager())
        );
    }

    @Override
    public Store toDomain() {
        return Store.restore(id, name, memberRow.toDomain());
    }
}
