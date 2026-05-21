package roomescape;

import roomescape.domain.Store;

public final class DomainTestFactory {

    public static final Store DEFAULT_STORE = Store.of(1L, "기본 매장");
    public static final Store GANGNAM_STORE = Store.of(2L, "강남점");
    public static final Store HONGDAE_STORE = Store.of(3L, "홍대점");

    private DomainTestFactory() {
    }
}
