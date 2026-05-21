package roomescape.store.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import roomescape.store.domain.Store;

import java.util.Optional;

@Repository
public class StoreRepository {

    private final JdbcTemplate jdbcTemplate;

    public StoreRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<Store> findById(Long id) {
        String sql = "SELECT id, name FROM store WHERE id = ?";
        return jdbcTemplate.query(sql, storeRowMapper(), id)
                .stream()
                .findFirst();
    }

    private RowMapper<Store> storeRowMapper() {
        return (rs, rowNum) -> new Store(
                rs.getLong("id"),
                rs.getString("name")
        );
    }
}
