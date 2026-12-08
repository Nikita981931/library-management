#!/usr/bin/env bash
set -euo pipefail

# Для дополнительного прогона создаётся отдельная база со случайным именем.
# Настройки рабочего приложения и база library_db не используются.
script_dir="$(dirname "${BASH_SOURCE[0]}")"
cd "$script_dir/.."

if [[ -x /Applications/Postgres.app/Contents/Versions/latest/bin/createdb ]]; then
    pg_tools=/Applications/Postgres.app/Contents/Versions/latest/bin
else
    pg_tools="$(dirname "$(command -v createdb)")"
fi

test_pg_user="${TEST_PG_USER:-$(id -un)}"
test_pg_port="${TEST_PG_PORT:-5432}"
test_db_name="library_lab5_test_$$_${RANDOM}"
test_db_created=false

cleanup() {
    if [[ "$test_db_created" == true ]]; then
        "$pg_tools/dropdb" -h localhost -p "$test_pg_port" -U "$test_pg_user" "$test_db_name"
        echo "Временная база тестов удалена: $test_db_name"
    fi
}
trap cleanup EXIT

"$pg_tools/createdb" -h localhost -p "$test_pg_port" -U "$test_pg_user" "$test_db_name"
test_db_created=true
echo "Временная база тестов: $test_db_name"

TEST_DB_URL="jdbc:postgresql://localhost:$test_pg_port/$test_db_name" \
TEST_DB_DRIVER=org.postgresql.Driver \
TEST_DB_USERNAME="$test_pg_user" \
TEST_DB_PASSWORD="${PGPASSWORD:-}" \
./mvnw -B verify
