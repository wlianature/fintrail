# FinTrail · 一键开发命令
# Windows 下如无 make：scoop install make / choco install make，或直接 docker compose up -d

SHELL := /bin/bash
COMPOSE := docker compose

.PHONY: help up down restart logs ps test test-api build clean eval lint

help:
	@echo "make up        起中间件（Milvus / MongoDB / Redis / etcd / MinIO）"
	@echo "make down      停并删除容器（保留数据卷）"
	@echo "make logs      跟踪日志"
	@echo "make test      编译 + 跑单测（api）"
	@echo "make build     打包（api）"
	@echo "make eval      评测（W9 才实现）"

up:
	$(COMPOSE) up -d
	@echo "等待 Milvus 健康检查通过：$(COMPOSE) ps"

down:
	$(COMPOSE) down

restart:
	$(COMPOSE) restart

logs:
	$(COMPOSE) logs -f --tail=100

ps:
	$(COMPOSE) ps

test: test-api

test-api:
	cd api && mvn -B -ntp verify

build:
	cd api && mvn -B -ntp -DskipTests package

clean:
	cd api && mvn -B -ntp clean

# W9 才会实现，先明确失败而不是假装成功
eval:
	@echo "评测脚本尚未实现：计划在 W9 交付"
	@exit 1

lint:
	@echo "lint 尚未配置（Java: spotless，Python: ruff，前端: eslint）——W2 补齐"
