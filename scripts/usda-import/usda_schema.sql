-- Fresh USDA reference schema. Run through import_usda.py, which owns the transaction.

-- Exact source column names are preserved, including spaces and capital letters.

-- Empty fields (quoted or unquoted) become NULL. Mixed food_category_id stays text.

-- No DROP, TRUNCATE, IF NOT EXISTS, guessed foreign keys, or data coercion.

CREATE SCHEMA usda;

CREATE TABLE usda."acquisition_samples" (
    "fdc_id_of_sample_food" bigint,
    "fdc_id_of_acquisition_food" bigint
);

CREATE TABLE usda."agricultural_samples" (
    "fdc_id" bigint PRIMARY KEY,
    "acquisition_date" date,
    "market_class" text,
    "treatment" text,
    "state" text
);

CREATE TABLE usda."branded_food" (
    "fdc_id" bigint PRIMARY KEY,
    "brand_owner" text,
    "brand_name" text,
    "subbrand_name" text,
    "gtin_upc" text,
    "ingredients" text,
    "not_a_significant_source_of" text,
    "serving_size" numeric,
    "serving_size_unit" text,
    "household_serving_fulltext" text,
    "branded_food_category" text,
    "data_source" text,
    "package_weight" text,
    "modified_date" date,
    "available_date" date,
    "market_country" text,
    "discontinued_date" date,
    "preparation_state_code" text,
    "trade_channel" text,
    "short_description" text,
    "material_code" text
);

CREATE TABLE usda."fndds_derivation" (
    "derivation code" text PRIMARY KEY,
    "derivation description" text
);

CREATE TABLE usda."fndds_ingredient_nutrient_value" (
    "ingredient code" text,
    "Ingredient description" text,
    "Nutrient code" text,
    "Nutrient value" numeric,
    "Nutrient value source" text,
    "FDC ID" bigint,
    "Derivation code" text,
    "SR AddMod year" integer,
    "Foundation year acquired" integer,
    "Start date" date,
    "End date" date
);

CREATE TABLE usda."food" (
    "fdc_id" bigint PRIMARY KEY,
    "data_type" text,
    "description" text,
    "food_category_id" text,
    "publication_date" date
);

CREATE TABLE usda."food_attribute" (
    "id" bigint PRIMARY KEY,
    "fdc_id" bigint,
    "seq_num" bigint,
    "food_attribute_type_id" bigint,
    "name" text,
    "value" text
);

CREATE TABLE usda."food_attribute_type" (
    "id" bigint PRIMARY KEY,
    "name" text,
    "description" text
);

CREATE TABLE usda."food_calorie_conversion_factor" (
    "food_nutrient_conversion_factor_id" bigint PRIMARY KEY,
    "protein_value" numeric,
    "fat_value" numeric,
    "carbohydrate_value" numeric
);

CREATE TABLE usda."food_category" (
    "id" bigint PRIMARY KEY,
    "code" text,
    "description" text
);

CREATE TABLE usda."food_component" (
    "id" bigint PRIMARY KEY,
    "fdc_id" bigint,
    "name" text,
    "pct_weight" numeric,
    "is_refuse" text,
    "gram_weight" numeric,
    "data_points" bigint,
    "min_year_acquired" bigint
);

CREATE TABLE usda."food_nutrient" (
    "id" bigint PRIMARY KEY,
    "fdc_id" bigint,
    "nutrient_id" bigint,
    "amount" numeric,
    "data_points" bigint,
    "derivation_id" bigint,
    "min" numeric,
    "max" numeric,
    "median" numeric,
    "loq" numeric,
    "footnote" text,
    "min_year_acquired" bigint,
    "percent_daily_value" numeric
);

CREATE TABLE usda."food_nutrient_conversion_factor" (
    "id" bigint PRIMARY KEY,
    "fdc_id" bigint
);

CREATE TABLE usda."food_nutrient_derivation" (
    "id" bigint PRIMARY KEY,
    "code" text,
    "description" text
);

CREATE TABLE usda."food_nutrient_source" (
    "id" bigint PRIMARY KEY,
    "code" text,
    "description" text
);

CREATE TABLE usda."food_portion" (
    "id" bigint PRIMARY KEY,
    "fdc_id" bigint,
    "seq_num" bigint,
    "amount" numeric,
    "measure_unit_id" bigint,
    "portion_description" text,
    "modifier" text,
    "gram_weight" numeric,
    "data_points" bigint,
    "footnote" text,
    "min_year_acquired" bigint
);

CREATE TABLE usda."food_protein_conversion_factor" (
    "food_nutrient_conversion_factor_id" bigint PRIMARY KEY,
    "value" numeric
);

CREATE TABLE usda."food_update_log_entry" (
    "id" bigint PRIMARY KEY,
    "description" text,
    "last_updated" date
);

CREATE TABLE usda."foundation_food" (
    "fdc_id" bigint PRIMARY KEY,
    "NDB_number" text,
    "footnote" text
);

CREATE TABLE usda."input_food" (
    "id" bigint PRIMARY KEY,
    "fdc_id" bigint,
    "fdc_id_of_input_food" bigint,
    "seq_num" bigint,
    "amount" numeric,
    "sr_code" text,
    "sr_description" text,
    "unit" text,
    "portion_code" text,
    "portion_description" text,
    "gram_weight" numeric,
    "retention_code" text
);

CREATE TABLE usda."lab_method" (
    "id" bigint PRIMARY KEY,
    "description" text,
    "technique" text
);

CREATE TABLE usda."lab_method_code" (
    "lab_method_id" bigint,
    "code" text
);

CREATE TABLE usda."lab_method_nutrient" (
    "lab_method_id" bigint,
    "nutrient_id" bigint
);

CREATE TABLE usda."market_acquisition" (
    "fdc_id" bigint PRIMARY KEY,
    "brand_description" text,
    "expiration_date" date,
    "label_weight" text,
    "location" text,
    "acquisition_date" date,
    "sales_type" text,
    "sample_lot_nbr" text,
    "sell_by_date" date,
    "store_city" text,
    "store_name" text,
    "store_state" text,
    "upc_code" text,
    "acquisition_number" text
);

CREATE TABLE usda."measure_unit" (
    "id" bigint PRIMARY KEY,
    "name" text
);

CREATE TABLE usda."microbe" (
    "id" bigint PRIMARY KEY,
    "foodId" bigint,
    "method" text,
    "microbe_code" text,
    "min_value" numeric,
    "max_value" numeric,
    "uom" text
);

CREATE TABLE usda."nutrient" (
    "id" bigint PRIMARY KEY,
    "name" text,
    "unit_name" text,
    "nutrient_nbr" text,
    "rank" numeric
);

CREATE TABLE usda."retention_factor" (
    "n.gid" bigint PRIMARY KEY,
    "n.code" text,
    "n.foodGroupId" text,
    "n.description" text
);

CREATE TABLE usda."sample_food" (
    "fdc_id" bigint PRIMARY KEY
);

CREATE TABLE usda."sr_legacy_food" (
    "fdc_id" bigint PRIMARY KEY,
    "NDB_number" text
);

CREATE TABLE usda."sub_sample_food" (
    "fdc_id" bigint PRIMARY KEY,
    "fdc_id_of_sample_food" bigint
);

CREATE TABLE usda."sub_sample_result" (
    "food_nutrient_id" bigint,
    "adjusted_amount" numeric,
    "lab_method_id" bigint,
    "nutrient_name" text
);

CREATE TABLE usda."survey_fndds_food" (
    "fdc_id" bigint PRIMARY KEY,
    "food_code" text,
    "wweia_category_code" text,
    "start_date" date,
    "end_date" date
);

CREATE TABLE usda."wweia_food_category" (
    "wweia_food_category" text PRIMARY KEY,
    "wweia_food_category_description" text
);

-- Secondary indexes are created by the importer after COPY.
