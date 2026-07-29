# 内部任务文档索引

> 客户中心内部调度任务文档，按业务类别分组。

## 文档列表

| 序号 | 类别 | 文档 | 所属模块 | 任务数 | 状态 |
|------|------|------|---------|-------|------|
| 01 | 客户数据维护任务 | [01-客户数据维护任务.md](01-客户数据维护任务.md) | customercenter | 7 Job（有效 6 个） | ✅ 已完成 |

## 快速导航

### 已完成文档

- **[客户数据维护任务](01-客户数据维护任务.md)** — 涵盖号码服务修复、实名卡信息刷新、变更日志修复、影像信息刷新、历史数据一致性校验等数据治理任务

### 任务一览

| Job 类名 | 说明 | 有效性 |
|---------|------|--------|
| CustomerContactCollectionFixJob | 号码服务 phoneTypeLatest 状态批量修复 | 有效 |
| CustomerContactCollectionFixImportJob | 号码服务待修复数据导入（从 DP 数据平台） | 有效 |
| CustomerCardRealNameFixJob | 刷新实名卡信息（补充 customerNo、owner 标志） | 有效 |
| CustomerChangeLogFixJob | 变更日志 currInfo 数据修复 | 有效 |
| CustomerImageFixJob | 刷新客户影像信息（身份证/人脸影像 ID） | 有效 |
| HistoryDataCheckJob | 历史数据一致性校验（通过 BizFlow 执行） | 有效 |
| DataFixJob | 空壳任务（无实际业务逻辑） | 空壳 |
