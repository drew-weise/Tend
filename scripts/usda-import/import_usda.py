#!/usr/bin/env python3
"""Fresh USDA CSV load. Requires Python 3.9+ and psycopg 3.

Run --check-only first. This script executes its sibling usda_schema.sql;
do NOT apply the SQL separately. All DDL, COPY, indexes and counts share one
transaction. A failed load leaves no usda schema. Existing schemas are refused.
Use libpq environment variables / .pgpass for credentials, never a password
in a command argument. Files must remain unchanged during an import.
"""
import argparse
import csv
from pathlib import Path
import sys
import time

TABLES = {'acquisition_samples': [('fdc_id_of_sample_food', 'bigint'),
                         ('fdc_id_of_acquisition_food', 'bigint')],
 'agricultural_samples': [('fdc_id', 'bigint'),
                          ('acquisition_date', 'date'),
                          ('market_class', 'text'),
                          ('treatment', 'text'),
                          ('state', 'text')],
 'branded_food': [('fdc_id', 'bigint'),
                  ('brand_owner', 'text'),
                  ('brand_name', 'text'),
                  ('subbrand_name', 'text'),
                  ('gtin_upc', 'text'),
                  ('ingredients', 'text'),
                  ('not_a_significant_source_of', 'text'),
                  ('serving_size', 'numeric'),
                  ('serving_size_unit', 'text'),
                  ('household_serving_fulltext', 'text'),
                  ('branded_food_category', 'text'),
                  ('data_source', 'text'),
                  ('package_weight', 'text'),
                  ('modified_date', 'date'),
                  ('available_date', 'date'),
                  ('market_country', 'text'),
                  ('discontinued_date', 'date'),
                  ('preparation_state_code', 'text'),
                  ('trade_channel', 'text'),
                  ('short_description', 'text'),
                  ('material_code', 'text')],
 'fndds_derivation': [('derivation code', 'text'), ('derivation description', 'text')],
 'fndds_ingredient_nutrient_value': [('ingredient code', 'text'),
                                     ('Ingredient description', 'text'),
                                     ('Nutrient code', 'text'),
                                     ('Nutrient value', 'numeric'),
                                     ('Nutrient value source', 'text'),
                                     ('FDC ID', 'bigint'),
                                     ('Derivation code', 'text'),
                                     ('SR AddMod year', 'integer'),
                                     ('Foundation year acquired', 'integer'),
                                     ('Start date', 'date'),
                                     ('End date', 'date')],
 'food': [('fdc_id', 'bigint'),
          ('data_type', 'text'),
          ('description', 'text'),
          ('food_category_id', 'text'),
          ('publication_date', 'date')],
 'food_attribute': [('id', 'bigint'),
                    ('fdc_id', 'bigint'),
                    ('seq_num', 'bigint'),
                    ('food_attribute_type_id', 'bigint'),
                    ('name', 'text'),
                    ('value', 'text')],
 'food_attribute_type': [('id', 'bigint'), ('name', 'text'), ('description', 'text')],
 'food_calorie_conversion_factor': [('food_nutrient_conversion_factor_id', 'bigint'),
                                    ('protein_value', 'numeric'),
                                    ('fat_value', 'numeric'),
                                    ('carbohydrate_value', 'numeric')],
 'food_category': [('id', 'bigint'), ('code', 'text'), ('description', 'text')],
 'food_component': [('id', 'bigint'),
                    ('fdc_id', 'bigint'),
                    ('name', 'text'),
                    ('pct_weight', 'numeric'),
                    ('is_refuse', 'text'),
                    ('gram_weight', 'numeric'),
                    ('data_points', 'bigint'),
                    ('min_year_acquired', 'bigint')],
 'food_nutrient': [('id', 'bigint'),
                   ('fdc_id', 'bigint'),
                   ('nutrient_id', 'bigint'),
                   ('amount', 'numeric'),
                   ('data_points', 'bigint'),
                   ('derivation_id', 'bigint'),
                   ('min', 'numeric'),
                   ('max', 'numeric'),
                   ('median', 'numeric'),
                   ('loq', 'numeric'),
                   ('footnote', 'text'),
                   ('min_year_acquired', 'bigint'),
                   ('percent_daily_value', 'numeric')],
 'food_nutrient_conversion_factor': [('id', 'bigint'), ('fdc_id', 'bigint')],
 'food_nutrient_derivation': [('id', 'bigint'), ('code', 'text'), ('description', 'text')],
 'food_nutrient_source': [('id', 'bigint'), ('code', 'text'), ('description', 'text')],
 'food_portion': [('id', 'bigint'),
                  ('fdc_id', 'bigint'),
                  ('seq_num', 'bigint'),
                  ('amount', 'numeric'),
                  ('measure_unit_id', 'bigint'),
                  ('portion_description', 'text'),
                  ('modifier', 'text'),
                  ('gram_weight', 'numeric'),
                  ('data_points', 'bigint'),
                  ('footnote', 'text'),
                  ('min_year_acquired', 'bigint')],
 'food_protein_conversion_factor': [('food_nutrient_conversion_factor_id', 'bigint'),
                                    ('value', 'numeric')],
 'food_update_log_entry': [('id', 'bigint'), ('description', 'text'), ('last_updated', 'date')],
 'foundation_food': [('fdc_id', 'bigint'), ('NDB_number', 'text'), ('footnote', 'text')],
 'input_food': [('id', 'bigint'),
                ('fdc_id', 'bigint'),
                ('fdc_id_of_input_food', 'bigint'),
                ('seq_num', 'bigint'),
                ('amount', 'numeric'),
                ('sr_code', 'text'),
                ('sr_description', 'text'),
                ('unit', 'text'),
                ('portion_code', 'text'),
                ('portion_description', 'text'),
                ('gram_weight', 'numeric'),
                ('retention_code', 'text')],
 'lab_method': [('id', 'bigint'), ('description', 'text'), ('technique', 'text')],
 'lab_method_code': [('lab_method_id', 'bigint'), ('code', 'text')],
 'lab_method_nutrient': [('lab_method_id', 'bigint'), ('nutrient_id', 'bigint')],
 'market_acquisition': [('fdc_id', 'bigint'),
                        ('brand_description', 'text'),
                        ('expiration_date', 'date'),
                        ('label_weight', 'text'),
                        ('location', 'text'),
                        ('acquisition_date', 'date'),
                        ('sales_type', 'text'),
                        ('sample_lot_nbr', 'text'),
                        ('sell_by_date', 'date'),
                        ('store_city', 'text'),
                        ('store_name', 'text'),
                        ('store_state', 'text'),
                        ('upc_code', 'text'),
                        ('acquisition_number', 'text')],
 'measure_unit': [('id', 'bigint'), ('name', 'text')],
 'microbe': [('id', 'bigint'),
             ('foodId', 'bigint'),
             ('method', 'text'),
             ('microbe_code', 'text'),
             ('min_value', 'numeric'),
             ('max_value', 'numeric'),
             ('uom', 'text')],
 'nutrient': [('id', 'bigint'),
              ('name', 'text'),
              ('unit_name', 'text'),
              ('nutrient_nbr', 'text'),
              ('rank', 'numeric')],
 'retention_factor': [('n.gid', 'bigint'),
                      ('n.code', 'text'),
                      ('n.foodGroupId', 'text'),
                      ('n.description', 'text')],
 'sample_food': [('fdc_id', 'bigint')],
 'sr_legacy_food': [('fdc_id', 'bigint'), ('NDB_number', 'text')],
 'sub_sample_food': [('fdc_id', 'bigint'), ('fdc_id_of_sample_food', 'bigint')],
 'sub_sample_result': [('food_nutrient_id', 'bigint'),
                       ('adjusted_amount', 'numeric'),
                       ('lab_method_id', 'bigint'),
                       ('nutrient_name', 'text')],
 'survey_fndds_food': [('fdc_id', 'bigint'),
                       ('food_code', 'text'),
                       ('wweia_category_code', 'text'),
                       ('start_date', 'date'),
                       ('end_date', 'date')],
 'wweia_food_category': [('wweia_food_category', 'text'),
                         ('wweia_food_category_description', 'text')]}


def preflight(directory):
    expected = {t + '.csv' for t in TABLES}
    actual = {p.name for p in directory.glob('*.csv')}
    if actual != expected:
        raise ValueError(f"CSV file set mismatch: missing={sorted(expected-actual)}, unexpected={sorted(actual-expected)}")
    snapshots = {}
    for table, columns in TABLES.items():
        path = directory / (table + '.csv')
        with path.open(encoding='utf-8-sig', newline='') as stream:
            header = next(csv.reader(stream, strict=True), None)
        if header != [c for c, _ in columns]:
            raise ValueError(f"{path.name}: header mismatch: {header!r}")
        st = path.stat()
        snapshots[table] = (st.st_size, st.st_mtime_ns)
    return snapshots


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--data-dir', type=Path, required=True)
    parser.add_argument('--dbname', default='usda', help='Database name only; host/user/password use standard PG* environment variables')
    parser.add_argument('--check-only', action='store_true', help='Check all filenames and headers without connecting; full value validation happens during COPY')
    args = parser.parse_args()
    directory = args.data_dir.expanduser().resolve(strict=True)
    snapshots = preflight(directory)
    print(f"Validated {len(TABLES)} headers; {sum(s[0] for s in snapshots.values()):,} source bytes.", flush=True)
    if args.check_only:
        return
    if args.dbname != 'usda':
        raise ValueError('This fresh loader only permits database usda; tend is never a target.')
    try:
        import psycopg
        from psycopg import sql
    except ImportError:
        raise ValueError('Install the driver: python3 -m pip install "psycopg[binary]>=3.2,<4"') from None
    schema = Path(__file__).with_name('usda_schema.sql').read_text(encoding='utf-8')
    started = time.monotonic()
    with psycopg.connect(dbname=args.dbname, application_name='usda_csv_import', connect_timeout=10) as conn:
        with conn.cursor() as cur:
            cur.execute("SET LOCAL search_path = pg_catalog")
            # Source mixes YYYY-MM-DD with M/D/YYYY. MDY accepts both.
            cur.execute("SET LOCAL DateStyle = 'ISO, MDY'")
            cur.execute("SET LOCAL client_encoding = 'UTF8'")
            cur.execute("SET LOCAL lock_timeout = '10s'")
            cur.execute("SELECT pg_try_advisory_xact_lock(847221905)")
            if not cur.fetchone()[0]:
                raise ValueError('Another USDA import is running.')
            cur.execute("SELECT current_database(), EXISTS (SELECT FROM pg_namespace WHERE nspname='usda')")
            database, exists = cur.fetchone()
            if database != 'usda' or exists:
                raise ValueError('Requires database usda with no existing usda schema. No data was changed.')
            cur.execute(schema)
            counts = {}
            for index, (table, columns) in enumerate(TABLES.items(), 1):
                path = directory / (table + '.csv')
                print(f"[{index}/{len(TABLES)}] COPY {table}", flush=True)
                statement = sql.SQL('COPY {} ({}) FROM STDIN WITH (FORMAT CSV, HEADER MATCH, NULL \'\', FORCE_NULL *, ENCODING \'UTF8\')').format(
                    sql.Identifier('usda', table), sql.SQL(', ').join(sql.Identifier(c) for c, _ in columns))
                with path.open('rb') as stream:
                    # Strip only an optional UTF-8 BOM; leave all CSV quoting intact.
                    if stream.read(3) != b'\xef\xbb\xbf':
                        stream.seek(0)
                    last_report = time.monotonic()
                    with cur.copy(statement) as copy:
                        while True:
                            block = stream.read(1024 * 1024)
                            if not block:
                                break
                            copy.write(block)
                            if time.monotonic() - last_report >= 10:
                                print(f"  {stream.tell():,}/{snapshots[table][0]:,} bytes streamed (not committed)", flush=True)
                                last_report = time.monotonic()
                counts[table] = cur.rowcount
                if counts[table] <= 0:
                    raise ValueError(f'{table}: empty data file or invalid COPY row count')
                print(f"  {counts[table]:,} rows copied", flush=True)
            if preflight(directory) != snapshots:
                raise ValueError('Source files changed during import; rolling back.')
            print('Building secondary indexes and validating counts...', flush=True)
            for table, columns in TABLES.items():
                names = [c for c, _ in columns]
                for column in ('fdc_id', 'nutrient_id', 'gtin_upc', 'foodId', 'food_nutrient_id'):
                    if column in names and (column != 'fdc_id' or table in {
                        'food_attribute', 'food_component', 'food_nutrient',
                        'food_nutrient_conversion_factor', 'food_portion', 'input_food'
                    }):
                        cur.execute(sql.SQL('CREATE INDEX ON {} ({})').format(sql.Identifier('usda', table), sql.Identifier(column)))
                cur.execute(sql.SQL('SELECT count(*) FROM {}').format(sql.Identifier('usda', table)))
                if cur.fetchone()[0] != counts[table]:
                    raise ValueError(f'{table}: count mismatch')
                cur.execute(sql.SQL('ANALYZE {}').format(sql.Identifier('usda', table)))
            print(f'All {len(TABLES)} table counts match COPY results; committing...', flush=True)
    print(f"Committed {sum(counts.values()):,} rows in {time.monotonic()-started:.1f}s. Schema: usda. Database: usda.")


if __name__ == '__main__':
    try:
        main()
    except KeyboardInterrupt:
        print('Cancelled. Any active import transaction was rolled back.', file=sys.stderr)
        sys.exit(130)
    except Exception as exc:
        print(f'FAILED: {exc}\nNo partial import is committed. Correct the cause before retrying.', file=sys.stderr)
        sys.exit(1)
