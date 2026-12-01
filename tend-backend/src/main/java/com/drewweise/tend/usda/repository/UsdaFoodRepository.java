package com.drewweise.tend.usda.repository;

import com.drewweise.tend.usda.dto.UsdaFoodSearchResult;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class UsdaFoodRepository {

    private final JdbcTemplate jdbc;

    public UsdaFoodRepository(
            @Qualifier("usdaJdbcTemplate") JdbcTemplate jdbc
    ) {
        this.jdbc = jdbc;
    }

    public List<UsdaFoodSearchResult> search(String query) {
        return jdbc.query("""
                SELECT fdc_id, description, data_type
                FROM food
                WHERE MATCH(description) AGAINST (?)
                LIMIT 10
                """,
                (rs, rowNum) -> new UsdaFoodSearchResult(
                        rs.getString("fdc_id"),
                        rs.getString("description"),
                        rs.getString("data_type")
                ),
                query
        );
    }

    public Optional<UsdaFoodSearchResult> findByFdcId(Long fdcId) {
        return jdbc.query("""
                SELECT fdc_id, description, data_type
                FROM food
                WHERE fdc_id = ?
                """,
                (rs, rowNum) -> new UsdaFoodSearchResult(
                        rs.getString("fdc_id"),
                        rs.getString("description"),
                        rs.getString("data_type")
                ),
                fdcId.toString()
        ).stream().findFirst();
    }
}