package roomescape.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import roomescape.domain.Store;

@Repository
public class StoreRepository {
    private static final RowMapper<Store> STORE_ROW_MAPPER = (rs, rowNum) ->
            Store.of(rs.getLong("id"), rs.getString("name"));

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    public StoreRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("store")
                .usingGeneratedKeyColumns("id");
    }

    public Store save(Store store) {
        Map<String, Object> params = Map.of("name", store.getName());
        long generatedKey = simpleJdbcInsert.executeAndReturnKey(params).longValue();
        return Store.of(generatedKey, store.getName());
    }

    public Optional<Store> findById(long id) {
        String sql = "SELECT id, name FROM store WHERE id = ?";
        List<Store> result = jdbcTemplate.query(sql, STORE_ROW_MAPPER, id);
        return result.stream().findFirst();
    }

    public List<Store> findAll() {
        String sql = "SELECT id, name FROM store";
        return jdbcTemplate.query(sql, STORE_ROW_MAPPER);
    }
}
