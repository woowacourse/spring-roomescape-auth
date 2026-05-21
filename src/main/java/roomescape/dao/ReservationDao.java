package roomescape.dao;

import roomescape.dao.row.ReservationRow;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReservationDao extends CommonDao<ReservationRow> {
    boolean existsByThemeIdAndTimeIdAndStoreIdAndDate(Long themeId, Long timeId, Long storeId, LocalDate date);

    boolean existsByThemeIdAndTimeIdAndStoreIdAndDateAndIdNot(Long themeId, Long timeId, Long storeId, LocalDate date, Long id);

    boolean existsByThemeId(Long themeId);

    boolean existsByTimeId(Long timeId);

    boolean existsByStoreId(Long storeId);

    List<ReservationRow> findByName(String name);

    ReservationRow update(ReservationRow row);

    Optional<ReservationRow> findByIdAndName(Long id, String name);
}
