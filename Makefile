# =====================================================================
#  Liquid Nutrition - Makefile
#  Cac lenh tien ich de build & chay du an
#  Dung: make <target>   (vd: make run)
# =====================================================================

# Cho phep ghi de qua dong lenh: make MVN=mvn DB_PASSWORD=xxx
MVN        ?= mvn
JAR        := target/liquid-nutrition.jar
CONTAINER  := liquid_nutrition_mysql
DB_USER    ?= root
DB_PASS    ?= root

.DEFAULT_GOAL := run
.PHONY: help up wait db build package run dev test clean down reset logs

help: ## Hien thi danh sach lenh
	@echo "Liquid Nutrition - cac lenh:"
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | \
		awk 'BEGIN{FS=":.*?## "}{printf "  make %-10s %s\n", $$1, $$2}'

up: ## Bat MySQL bang Docker
	docker compose up -d

wait: up ## Cho MySQL san sang nhan ket noi
	@echo ">> Cho MySQL san sang..."
	@for i in $$(seq 1 60); do \
		if docker exec $(CONTAINER) mysqladmin ping -u$(DB_USER) -p$(DB_PASS) --silent 2>/dev/null | grep -q alive; then \
			echo ">> MySQL READY"; exit 0; \
		fi; sleep 2; \
	done; echo ">> Het thoi gian cho MySQL"; exit 1

db: wait ## Nap schema + du lieu mau (db/init.sql)
	@echo ">> Nap schema + du lieu mau..."
	@docker exec -i $(CONTAINER) mysql --default-character-set=utf8mb4 -u$(DB_USER) -p$(DB_PASS) < db/init.sql
	@echo ">> Da nap xong CSDL liquid_nutrition"

build: ## Bien dich ma nguon
	$(MVN) -q compile

package: ## Dong goi fat-jar (bo qua test)
	$(MVN) -q package -DskipTests

$(JAR):
	$(MVN) -q package -DskipTests

run: db $(JAR) ## (mac dinh) Bat DB + nap data + chay ung dung
	@echo ">> Chay ung dung..."
	java -jar $(JAR)

dev: db ## Chay nhanh khi phat trien (mvn exec, khong dong goi)
	$(MVN) -q exec:java

test: db ## Chay JUnit test (can MySQL dang chay)
	$(MVN) test

reset: db ## Reset CSDL ve du lieu mau sach
	@echo ">> Da reset CSDL ve trang thai mau."

logs: ## Xem log container MySQL
	docker compose logs -f mysql

down: ## Tat MySQL (giu du lieu)
	docker compose down

clean: ## Xoa thu muc build + tat & xoa hoan toan container/volume
	$(MVN) -q clean || true
	docker compose down -v
