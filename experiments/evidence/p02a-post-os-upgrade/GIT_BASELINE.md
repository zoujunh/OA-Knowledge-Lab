# ENV-04 Git 基线

Git 2.51.0.windows.1。origin https://github.com/zoujunh/OA-Knowledge-Lab.git。C 盘隔离工作树接手 detached 且干净，远端与 PR #10 为 12f326a305f650dda86263ff175b6e9f3ff0bdeb。另一个桌面 review 工作区有 1 个修改文件和 11 个未跟踪文件，未触及也不判定其归属。

PR #6～#10 均 Draft/Open，连接关系 p02/implementation-20261208 → review/p02a-a02-independent-review → fix/p02a-consolidated-r02-r04 → fix/p02a-chatgpt-review-r1 → feat/p02a-a03-consolidated → p02/a02-1-g0-06-authorized。git fsck --full --no-dangling 退出 0。相对 PR #9 f67d55b514c4cd4ed607c84f4fbad5368e737b44，冻结规格、POM、迁移及关键配置无差异。

```text
Diff protected rc=0
100644 blob 2723be757e5eb29f95c920978c110de7f5cb1945	backend/db/migrations/DB-00__stable_roots.sql
100644 blob 68dd9e93d74420685603accf8ad8a7a118809ab7	backend/db/migrations/DB-01__raw_document.sql
100644 blob 3ebdc63cf061cef5c566c8343ee879c163a049ed	backend/db/migrations/DB-02__mapping_and_scope.sql
100644 blob 2b8cdc0b45efd0692d0a7b2667838157a6f34e1f	backend/db/migrations/DB-03__wiki.sql
100644 blob 9bb05956ba45b913d63cc04844d241dd42cabf27	backend/db/migrations/DB-04__retrieval_and_run.sql
100644 blob 1e5d87c13288d95f926d11aa6fc903f853ec7e1a	backend/db/migrations/DB-05__outcome_and_outbox.sql
100644 blob 312d13bb455dbc3b1f4640896ea30f0815671013	backend/db/migrations/FK-01__acyclic.sql
100644 blob db7d0a2530debc3b6cc913bfa3ff83d91489b49e	backend/db/migrations/FK-02__cycle_base.sql
100644 blob 4ea90c88dbbfc2d0c3b2ffe4093c1da42ff830f9	backend/db/migrations/FK-03__cycle_pointers.sql
```

[PR #10 上轮独立复审](https://github.com/zoujunh/OA-Knowledge-Lab/pull/10#issuecomment-7521571614)
