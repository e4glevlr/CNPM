#!/usr/bin/env bash
# Khoi dong CSDL MySQL (Docker), nap schema + du lieu mau, roi chay ung dung.
set -e
cd "$(dirname "$0")"

echo ">> Khoi dong MySQL (Docker)..."
docker compose up -d

echo ">> Cho MySQL san sang..."
for i in $(seq 1 60); do
  if docker exec liquid_nutrition_mysql mysqladmin ping -uroot -proot --silent 2>/dev/null | grep -q "alive"; then
    echo ">> MySQL READY"; break
  fi
  sleep 2
done

echo ">> Nap schema + du lieu mau (db/init.sql)..."
docker exec -i liquid_nutrition_mysql mysql --default-character-set=utf8mb4 -uroot -proot < db/init.sql

echo ">> Build & chay ung dung..."
if [ -f target/liquid-nutrition.jar ]; then
  java -jar target/liquid-nutrition.jar
else
  mvn -q package -DskipTests && java -jar target/liquid-nutrition.jar
fi
