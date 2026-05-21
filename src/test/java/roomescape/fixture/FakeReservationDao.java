package roomescape.fixture;

import org.springframework.dao.DuplicateKeyException;
import roomescape.dao.ReservationDao;
import roomescape.dao.row.ReservationRow;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static roomescape.fixture.FakeDatabase.generateReservationId;
import static roomescape.fixture.FakeDatabase.reservations;

public class FakeReservationDao implements ReservationDao {

    @Override
    public List<ReservationRow> findAll() {
        return List.copyOf(reservations.values());
    }

    @Override
    public Optional<ReservationRow> findById(Long id) {
        return Optional.ofNullable(reservations.get(id));
    }

    @Override
    public ReservationRow create(ReservationRow reservation) {
        if (existsByThemeIdAndTimeIdAndStoreIdAndDate(
                reservation.themeRow().id(),
                reservation.timeRow().id(),
                reservation.storeRow().id(),
                reservation.date())) {
            throw new DuplicateKeyException("uk_theme_time_store_date");
        }

        Long id = generateReservationId();
        ReservationRow saved = new ReservationRow(
                id,
                reservation.name(),
                reservation.date(),
                reservation.timeRow(),
                reservation.themeRow(),
                reservation.storeRow()
        );
        reservations.put(id, saved);
        return saved;
    }

    @Override
    public int delete(Long id) {
        ReservationRow removed = reservations.remove(id);
        return removed == null ? 0 : 1;
    }

    @Override
    public boolean existsById(Long id) {
        return reservations.containsKey(id);
    }

    @Override
    public boolean existsByThemeIdAndTimeIdAndStoreIdAndDate(Long themeId, Long timeId, Long storeId, LocalDate date) {
        return reservations.values().stream()
                .anyMatch(r ->
                        r.themeRow().id().equals(themeId)
                                && r.timeRow().id().equals(timeId)
                                && r.storeRow().id().equals(storeId)
                                && r.date().equals(date));
    }

    @Override
    public boolean existsByThemeIdAndTimeIdAndStoreIdAndDateAndIdNot(Long themeId, Long timeId, Long storeId, LocalDate date, Long id) {
        return reservations.values().stream()
                .anyMatch(r ->
                        r.themeRow().id().equals(themeId)
                                && r.timeRow().id().equals(timeId)
                                && r.storeRow().id().equals(storeId)
                                && r.date().equals(date)
                                && !r.id().equals(id));
    }

    @Override
    public boolean existsByThemeId(Long themeId) {
        return reservations.values().stream()
                .anyMatch(r -> r.themeRow().id().equals(themeId));
    }

    @Override
    public boolean existsByTimeId(Long timeId) {
        return reservations.values().stream()
                .anyMatch(r -> r.timeRow().id().equals(timeId));
    }

    @Override
    public boolean existsByStoreId(Long storeId) {
        return reservations.values().stream()
                .anyMatch(r -> r.storeRow().id().equals(storeId));
    }

    @Override
    public List<ReservationRow> findByName(String name) {
        return reservations.values().stream()
                .filter(r -> r.name().equals(name))
                .toList();
    }

    @Override
    public ReservationRow update(ReservationRow reservation) {
        if (existsByThemeIdAndTimeIdAndStoreIdAndDateAndIdNot(
                reservation.themeRow().id(),
                reservation.timeRow().id(),
                reservation.storeRow().id(),
                reservation.date(),
                reservation.id())) {
            throw new DuplicateKeyException("uk_theme_time_store_date");
        }
        reservations.put(reservation.id(), reservation);
        return reservation;
    }

    @Override
    public Optional<ReservationRow> findByIdAndName(Long id, String name) {
        return reservations.values().stream()
                .filter(r -> r.id().equals(id) && r.name().equals(name))
                .findFirst();
    }
}
