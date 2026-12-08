# 贡献说明

## 本地环境

JDK 17、Maven 3.9+、Docker Compose。抓取脚本要 Python 3.11+，前端要 Node 22+

```bash
cp .env.example .env
make up      # 起中间件
make test    # 编译 + 单测
```

没装 make 的话，等价命令是 `docker compose up -d` 和 `cd api && mvn -B verify`。

## 分支和提交

分支名用 `feat/xxx`、`fix/xxx`、`docs/xxx`、`chore/xxx`。

提交信息按 [Conventional Commits](https://www.conventionalcommits.org/) 写：

```
feat(api): 增加回答期证据校验
fix(retrieval): 修正单位继承丢失导致的千倍误差
docs(adr): 补充数据源许可证结论
test(eval): 增加数值题回归用例
```

正文写清为什么改。改了什么，diff 里已经有了。

## PR

提 PR 前确认几件事：

- 本地 `make test` 通过
- CI 绿
- 新增的 TODO 带周次或 issue 编号
- 涉及设计取舍的，更新 `docs/decisions/` 或在 PR 里说明理由
- 没有真实 key、真实数据、内部系统名

## 不能提交的东西

- `.env` 和任何真实 key。公开仓库的历史删不掉。
- `data/` 下的原始数据。数据源没给再分发权利，见 [docs/decisions/0001](docs/decisions/0001-数据源与许可证.md)。
- 大文件，包括 PDF 和向量文件。

CI 里的 leak-guard 会扫密钥和禁用词。禁用词表放在 Actions Secret `PRIVATE_DENYLIST`，逗号分隔，明文词表不进仓库——写进仓库的话，防护本身就泄露了。

## 数据

这个项目对数据没有再分发权利。想把数据顺便提交上去的改动会被拒。
