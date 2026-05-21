package roomescape.repository;

import java.util.Optional;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import roomescape.domain.Store;

@Repository
public class StoreJdbcRepository implements StoreRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Store> storeRowMapper = (rs, rowNum) -> new Store(
            rs.getLong("id"),
            rs.getString("name")
    );

    public StoreJdbcRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Store> findById(Long id) {
        String sql = "SELECT id, name FROM store WHERE id = ?";
        try {
            return Optional.ofNullable(jdbcTemplate.queryForObject(sql, storeRowMapper, id));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }
}