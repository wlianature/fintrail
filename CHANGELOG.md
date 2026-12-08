# Changelog

格式按 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/)，版本号按 [SemVer](https://semver.org/lang/zh-CN/)。

## [Unreleased]

### Added

- 仓库骨架：README、LICENSE(MIT)、CONTRIBUTING、CHANGELOG、Makefile、`.env.example`
- 数据源与许可证 ADR，说明 `data/` 为什么不入库
- `docker-compose.yml`：etcd、MinIO、Milvus、MongoDB、Redis
- `api/`：Spring Boot 3 骨架、健康检查接口、单测
- CI：Java 构建与单测、前端占位检查、密钥与禁用词扫描
