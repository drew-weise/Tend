package com.drewweise.tend.usda.repository;

import com.drewweise.tend.usda.dto.UsdaFoodSearchResult;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.stream.Collectors;

@Repository
public class UsdaFoodRepository {
    private final JdbcTemplate tendJdbcTemplate;
    private final JdbcTemplate usdaJdbcTemplate;

    public UsdaFoodRepository(
            @Qualifier("tendJdbcTemplate") JdbcTemplate tendJdbcTemplate,
            @Qualifier("usdaJdbcTemplate") JdbcTemplate usdaJdbcTemplate) {
        this.tendJdbcTemplate = tendJdbcTemplate;
        this.usdaJdbcTemplate = usdaJdbcTemplate;
    }

    public Optional<UsdaFoodSearchResult> findByFdcId(Long fdcId) {
        return usdaJdbcTemplate.query(
                "SELECT fdc_id, description, data_type FROM food WHERE fdc_id = ? LIMIT 1",
                (rs, rowNum) -> new UsdaFoodSearchResult(rs.getString("fdc_id"),
                        rs.getString("description"), rs.getString("data_type")),
                fdcId.toString()).stream().findFirst();
    }

    public List<UsdaFoodSearchResult> search(String query) {
        String search = normalize(query);
        if (search.length() < 2) return List.of();
        List<String> terms = Arrays.stream(search.split(" ")).distinct().toList();

        // Match each term independently so "ground beef" also finds "Beef, ground".
        String conditions = terms.stream().map(term -> "LOWER(name) LIKE ?")
                .collect(Collectors.joining(" AND "));
        String genericSql = """
                SELECT usda_fdc_id AS fdc_id, name AS description, 'REFERENCE' AS data_type
                FROM foods
                WHERE user_id IS NULL AND usda_fdc_id IS NOT NULL AND
                """ + conditions + " ORDER BY CHAR_LENGTH(name), name, usda_fdc_id LIMIT 100";
        Object[] parameters = terms.stream().map(term -> "%" + term + "%").toArray();
        List<UsdaFoodSearchResult> candidates = new ArrayList<>(tendJdbcTemplate.query(
                genericSql,
                (rs, rowNum) -> new UsdaFoodSearchResult(rs.getString("fdc_id"),
                        rs.getString("description"), rs.getString("data_type")), parameters));

        // Keep the inexpensive branded lookup from the original combined search.
        String booleanSearch = "+" + String.join("* +", terms) + "*";
        candidates.addAll(usdaJdbcTemplate.query("""
                SELECT fdc_id, description, data_type FROM food
                WHERE data_type = 'branded_food'
                  AND MATCH(description) AGAINST (? IN BOOLEAN MODE)
                LIMIT 50
                """,
                (rs, rowNum) -> new UsdaFoodSearchResult(rs.getString("fdc_id"),
                        rs.getString("description"), rs.getString("data_type")), booleanSearch));

        return rank(candidates, search);
    }

    static List<UsdaFoodSearchResult> rank(List<UsdaFoodSearchResult> candidates, String query) {
        String search = normalize(query);
        if (search.length() < 2) return List.of();
        List<String> terms = Arrays.asList(search.split(" "));
        Comparator<UsdaFoodSearchResult> order = Comparator
                .comparingInt((UsdaFoodSearchResult food) -> score(food, search, terms)).reversed()
                .thenComparingInt(food -> food.description().length())
                .thenComparing(UsdaFoodSearchResult::description)
                .thenComparing(UsdaFoodSearchResult::fdcId);
        // The same USDA ID can occur in both sources; return it only once.
        Map<String, UsdaFoodSearchResult> unique = new LinkedHashMap<>();
        candidates.stream().filter(food -> food.fdcId() != null && food.description() != null)
                .sorted(order).forEach(food -> unique.putIfAbsent(food.fdcId(), food));
        return unique.values().stream().limit(10).toList();
    }

    private static int score(UsdaFoodSearchResult food, String search, List<String> terms) {
        String name = normalize(food.description());
        List<String> words = Arrays.asList(name.split(" "));
        int score = "REFERENCE".equals(food.dataType()) ? 40 : 0;
        if (name.equals(search)) score += 300;
        if (terms.stream().allMatch(term -> words.stream().anyMatch(word -> matchesWord(word, term)))) {
            score += 120;
            // A short, reordered name such as "Beef, ground" is still an exact food match.
            if (words.size() == terms.size()) score += 150;
        }
        if (name.startsWith(search)) score += 40;
        for (String term : terms) {
            if (words.stream().anyMatch(word -> matchesWord(word, term))) score += 20;
            else if (words.stream().anyMatch(word -> word.startsWith(term))) score += 5;
        }
        if (words.contains("raw") || words.contains("plain")) score += 15;
        return score;
    }

    private static boolean matchesWord(String word, String term) {
        return word.equals(term) || word.equals(term + "s");
    }

    private static String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N}]+", " ").trim();
    }
}
