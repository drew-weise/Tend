package com.drewweise.tend.usda.repository;

import com.drewweise.tend.usda.dto.UsdaFoodSearchResult;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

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
                SELECT fdc_id, description
                FROM usda.food
                WHERE to_tsvector('english', coalesce(description, ''))
                      @@ plainto_tsquery('english', ?)
                ORDER BY fdc_id
                LIMIT 10
                """,
                (rs, rowNum) -> new UsdaFoodSearchResult(
                        rs.getString("fdc_id"),
                        rs.getString("description")
                ),
                query
        );
    }

    public boolean existsByFdcId(Long fdcId) {
        return Boolean.TRUE.equals(jdbc.queryForObject(
                "SELECT EXISTS(SELECT 1 FROM usda.food WHERE fdc_id = ?)",
                Boolean.class,
                fdcId
        ));
    }
}