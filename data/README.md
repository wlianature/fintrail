# data/

这个目录在 `.gitignore` 里，只有本文件会进仓库。

数据源（交易所和巨潮的公告、akshare 的公开接口）没有给商业使用和再分发权利。把 PDF 或抓取快照提交上来，等于未授权再分发。依据见
[docs/decisions/0001](../docs/decisions/0001-数据源与许可证.md)。

代码是 MIT，但 MIT 只管代码，不管数据。

## 本地怎么放

```bash
make fetch SYMBOLS=600519,000001 YEARS=2022-2024   # W2 提供
```

抓下来的结构：

```
data/
├── raw/<symbol>/<year>/<doc_id>.pdf
├── meta/<doc_id>.json        # source_url / fetched_at / sha256 / license_note
└── snapshots/<snapshot_id>.json
```

`meta` 里那三项（来源 URL、抓取时间、文件哈希）是必须的。

## 对外展示

页面只放片段、出处链接和抓取时间。不提供原件下载。
