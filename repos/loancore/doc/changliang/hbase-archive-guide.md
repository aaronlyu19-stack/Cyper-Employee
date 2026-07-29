# 客户账核心订单归档 HBase 详细设计

## 一、概述

### 1.1 背景与目标

客户账（loancore）系统中订单数据量随业务增长不断膨胀，已结清/终态订单占据大量 MySQL 存储资源并影响查询性能。本方案将终态订单数据归档至 HBase 冷存储，降低 MySQL 数据量，同时保证业务查询的透明性和可回滚能力。

### 1.2 设计原则

| 原则 | 说明 |
|------|------|
| **三步归档** | 先写 HBase -> 记录归档用户 -> 再删 MySQL，保证数据不丢失 |
| **幂等性** | 每步操作写入前先查目标是否已存在，支持重复执行 |
| **可回滚** | 支持从 HBase 将数据恢复回 MySQL |
| **灰度可控** | 归档查询通过灰度开关逐步放量 |
| **异常隔离** | 单条记录失败不影响批次内其他记录 |

---

## 二、整体架构

```
┌─────────────────────────────────────────────────────────────────────┐
│                        外部数据准备层                                 │
│  Dataphin (ads_app_recon_loan_arch_data_coolingtower_today)         │
│  注意: 每批次不超过300w行（OSS下载限制100文件）                        │
└─────────────────────┬───────────────────────────────────────────────┘
                      │ dataMigrateJob (dataSource=DP)
                      ▼
┌─────────────────────────────────────────────────────────────────────┐
│                    数据导入层 (Step 0)                                │
│  dataMigrateJob -> DataMigrateService -> DPDataMigrateService       │
│  写入: data_migrate_task (SUCCESS) + data_migrate_detail (INIT)     │
└─────────────────────┬───────────────────────────────────────────────┘
                      │ archLoanInfoJob (archType=ARCH_LOAN)
                      ▼
┌─────────────────────────────────────────────────────────────────────┐
│                    归档写入层 (Step 1)                                │
│  LoanArchProcessService -> LoanArchService.archLoanInfo()           │
│  MySQL(12张表) -> HBase(ossplus:cls_term_arch_info)                 │
│  detail: INIT -> PROCESSING                                         │
└─────────────────────┬───────────────────────────────────────────────┘
                      │ archLoanInfoJob (archType=ARCH_USER)
                      ▼
┌─────────────────────────────────────────────────────────────────────┐
│                   归档用户标记层 (Step 2)                              │
│  LoanArchService.archUser()                                         │
│  写入: loan_arch_user (SYNC) + Redis分布式锁                         │
│  detail: PROCESSING -> SYNC                                         │
└─────────────────────┬───────────────────────────────────────────────┘
                      │ archLoanInfoJob (archType=DELETE_ARCHED_LOAN)
                      ▼
┌─────────────────────────────────────────────────────────────────────┐
│                   源数据删除层 (Step 3)                                │
│  LoanArchService.deleteLoanInfo()                                   │
│  校验HBase已归档 -> 删除MySQL 12张源表                                │
│  账单制(Z): 保留cls_loan_acct                                        │
│  detail: SYNC -> SUCCESS                                             │
└─────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│                     回滚层 (按需)                                     │
│  入口1: archLoanInfoJob (archType=ROLLBACK_ARCHED_LOAN, billNos=[]) │
│  入口2: MQ (accountingoperation.exchange.orderUnarchive)             │
│         -> LoanCommonConsumer.loanArchRollback()                     │
│  HBase -> MySQL + 删除HBase                                         │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 三、数据模型设计

### 3.1 HBase 表结构

#### 表 1: `ossplus:cls_term_arch_info`（分期归档主表）

| 属性 | 值 |
|------|-----|
| **RowKey** | `termId`（分期ID） |
| **列簇** | `f` |
| **设计特点** | 宽表设计，每行存储完整订单+分期数据（冗余），一个N期订单产生N行 |

| 列名（family=f） | 类型 | 说明 |
|---|---|---|
| `term_id` | String | 分期ID（= RowKey） |
| `bill_no` | String | 借据号（二级索引列） |
| `uid` | String | 用户ID（二级索引列） |
| `cus_order_no` | String | 客户订单号（二级索引列） |
| `cls_loan` | ClsLoan (JSON) | 订单主表完整数据 |
| `cls_loan_reg` | ClsLoanReg (JSON) | 订单注册表 |
| `cls_loan_def` | ClsLoanDef (JSON) | 订单定义表 |
| `cls_loan_acct` | ClsLoanAcct (JSON) | 借款账户表 |
| `cls_loan_tag` | ClsLoanTag (JSON) | 订单标签表 |
| `cls_loan_ext` | ClsLoanExt (JSON) | 订单扩展表 |
| `cls_term` | ClsTerm (JSON) | 分期表 |
| `cls_term_tag` | ClsTermTag (JSON) | 分期标签表 |
| `cls_term_ext` | ClsTermExt (JSON) | 分期扩展表 |

#### 表 2: `ossplus:cls_loan_snapshot_arch_info`（订单快照归档表）

| 属性 | 值 |
|------|-----|
| **RowKey** | `billNo`（借据号） |
| **列簇** | `f` |

| 列名 | 类型 | 说明 |
|---|---|---|
| `bill_no` | String | 借据号 |
| `cls_loan_snapshot` | ClsLoanSnapshot (JSON) | 订单快照完整数据 |

### 3.2 MySQL 管控表

#### 表: `data_migrate_task`（迁移任务表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| data_source | VARCHAR(20) | 数据来源（DP=Dataphin） |
| db_name | VARCHAR(50) | 数据库名 |
| table_name | VARCHAR(30) | 数据表名 |
| fileds | VARCHAR(1000) | 字段列表（逗号分隔） |
| handle_status | VARCHAR(20) | INIT / PROCESSING / SUCCESS / FAILED |
| total_number | INTEGER | 总条数 |
| task_type | VARCHAR(20) | ARCH_HBASE / ARCH_LOAN_SNAPSHOT |
| comment | VARCHAR(500) | 备注 |

#### 表: `data_migrate_detail`（迁移明细表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键（用于分片取模） |
| task_id | BIGINT | 关联 task.id |
| batch_no | VARCHAR(36) | 批次号 |
| uid | VARCHAR(36) | 用户ID |
| biz_key | VARCHAR(50) | 业务主键（= billNo） |
| dynamic_fields | VARCHAR(1000) | 动态扩展字段 |
| handle_status | VARCHAR(20) | INIT / PROCESSING / SYNC / SUCCESS / FAILED |
| comment | VARCHAR(500) | 失败原因等 |

#### 表: `loan_arch_user`（归档用户表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| uid | VARCHAR(36) | 用户ID（UNIQUE） |
| arch_status | VARCHAR(20) | SYNC（已同步）/ CANCEL（取消同步） |

### 3.3 归档涉及的 MySQL 源表（读取 + 删除）

| 表名 | 归档时读取 | 删除时删除 | 回滚时写回 | 备注 |
|------|:---:|:---:|:---:|------|
| `cls_loan` | Y | Y | Y | archTable 字段清空 |
| `cls_loan_acct` | Y | Y (非账单制) | Y (非账单制) | 账单制保留 |
| `cls_loan_reg` | Y | Y | Y | |
| `cls_loan_def` | Y | Y | Y | |
| `cls_loan_ext` | Y | Y | Y | |
| `cls_loan_tag` | Y | Y | Y | |
| `cls_term` | Y | Y | Y | |
| `cls_term_his0` | - | Y | - | 仅删除，不归档到HBase |
| `cls_term_his1` | - | Y | - | 仅删除 |
| `cls_term_his2` | - | Y | - | 仅删除 |
| `cls_term_tag` | Y | Y | Y | |
| `cls_term_ext` | Y | Y | Y | |
| `cls_stmt` | 校验用 | - | - | 账单制校验是否结清 |
| `cls_loan_snapshot` | Y | Y | - | 快照归档专用 |

---

## 四、详细流程设计

### 4.1 状态机

```
data_migrate_detail.handle_status 状态流转:

  ┌──────┐  ARCH_LOAN   ┌────────────┐  ARCH_USER  ┌──────┐  DELETE_ARCHED_LOAN  ┌─────────┐
  │ INIT │────────────>│ PROCESSING │───────────>│ SYNC │──────────────────>│ SUCCESS │
  └──┬───┘              └─────┬──────┘             └──┬───┘                   └─────────┘
     │                        │                       │
     └─> FAILED              └─> FAILED              └─> FAILED
         (可重试)                (可重试)                (可重试)
```

### 4.2 Step 0: 数据导入（dataMigrateJob）

**触发方式**: 调度平台执行 `dataMigrateJob`

**入参**:
```json
{
  "dataSource": "DP",
  "databaseName": "ads_app_recon",
  "tableName": "ads_app_recon_loan_arch_data_coolingtower_today",
  "fields": "bat_no,uid,biz_key,lon_sts,pid_out_dte,cre_at,up_at"
}
```

**流程**:
1. 校验入参: fields 必须含 `uid` 和 `biz_key`
2. 默认 taskType = `ARCH_HBASE`
3. 幂等校验: 若已有 `PROCESSING` 状态的同表任务则跳过
4. 从 Dataphin（OSS）下载数据文件
5. 写入 `data_migrate_task`（SUCCESS）+ `data_migrate_detail`（INIT）

**约束**: 每批次不超过 300w 行（OSS 文件下载上限 100 个）

### 4.3 Step 1: 归档订单到 HBase（archLoanInfoJob + ARCH_LOAN）

**触发方式**: 调度平台执行 `archLoanInfoJob`，Trigger: `archLoanInfoTrigger`

**入参** (`ClsLoanArchExternalData`):
```json
{
  "archType": "ARCH_LOAN",
  "nThread": 5,
  "limit": 500,
  "shardingTotal": 1,
  "shardingItem": 0
}
```

**流程**:
1. 查询 `data_migrate_task`（status=SUCCESS, type=ARCH_HBASE），按 `updated_at DESC` 取最新一条
2. 分片分页查询 `data_migrate_detail`（status=INIT），分片规则: `mod(id, shardingTotal) = shardingItem`
3. 多线程（默认5线程，队列上限500）逐条处理:
   - 从 MySQL 读取订单全量数据: `cls_loan` + `cls_loan_acct` + `cls_loan_reg` + `cls_loan_def` + `cls_loan_tag` + `cls_loan_ext`
   - **校验**: 订单必须已终态 (`loanStatus.isEnd()`)
   - 从 MySQL 读取分期全量数据: `cls_term`（通过 `clsTermQueryService`）+ `cls_term_tag` + `cls_term_ext`
   - **校验**: 所有分期必须已终态（除非订单状态=E 出让）；账单制额外校验 `cls_stmt` 全部结清
   - 组装 `ClsTermArchInfo` 列表（每期一行，包含完整 loan 级 + term 级数据）
   - **幂等**: HBase 中已存在该 billNo 则跳过
   - `hbaseService.saveBatch(map<termId, ClsTermArchInfo>)` 批量写入 HBase
   - 更新 detail 状态: `INIT` -> `PROCESSING`
4. 异常记录: 单条失败标记 detail 为 `FAILED`，写入 comment

### 4.4 Step 2: 归档用户标记（archLoanInfoJob + ARCH_USER）

**触发方式**: 调度平台执行 `archLoanInfoJob`，Trigger: `archUserTrigger`

**入参**:
```json
{ "archType": "ARCH_USER" }
```

**流程**:
1. 查询 detail（status=PROCESSING）
2. 逐条处理:
   - 获取 Redis 分布式锁: `loancorejob:archUser:{uid}`
   - 查询 `loan_arch_user` 表，uid 不存在则新建（arch_status=SYNC）
   - 释放锁
   - 更新 detail 状态: `PROCESSING` -> `SYNC`

**设计要点**: `loan_arch_user` 表用于后续查询时快速判断该用户是否有已归档数据，避免每次都扫 HBase。

### 4.5 Step 3: 删除 MySQL 源数据（archLoanInfoJob + DELETE_ARCHED_LOAN）

**触发方式**: 调度平台执行 `archLoanInfoJob`，Trigger: `deleteArchUserTrigger`

**入参**:
```json
{ "archType": "DELETE_ARCHED_LOAN" }
```

**流程**:
1. 查询 detail（status=SYNC）
2. 逐条处理:
   - **安全校验**: 调用 `hbaseService.getByColumn` 确认 HBase 中已有该 billNo 数据
   - 查询 MySQL `cls_loan` 获取产品类型
   - **区分处理**:
     - 账单制（`ProductGroupType.Z`）: 删除 5 张 loan 表（**保留 `cls_loan_acct`**）+ 6 张 term 表
     - 非账单制: 删除 6 张 loan 表 + 6 张 term 表
   - 更新 detail 状态: `SYNC` -> `SUCCESS`

**删除的表清单**:

| 类别 | 删除的表 |
|------|---------|
| loan 级 | `cls_loan`, `cls_loan_acct`(非账单制), `cls_loan_reg`, `cls_loan_def`, `cls_loan_ext`, `cls_loan_tag` |
| term 级 | `cls_term`, `cls_term_his0`, `cls_term_his1`, `cls_term_his2`, `cls_term_tag`, `cls_term_ext` |

### 4.6 归档回滚（rollbackLoanInfo）

**触发方式** (两种):

| 入口 | 触发方式 | 适用场景 |
|------|---------|---------|
| archLoanInfoJob | 调度平台手动触发，传入 billNos 列表 | 批量回滚 |
| MQ 消息 | accountingoperation 服务发送解除归档消息 | 记账运营需要调账等场景 |

**Job 回滚入参**:
```json
{
  "archType": "ROLLBACK_ARCHED_LOAN",
  "billNos": ["BT20181221001942", "BT20181216007444"]
}
```

**MQ 配置**:
- Exchange: `accountingoperation.exchange.orderUnarchive`（fanout）
- Queue: `loancore.queue.loanArchRollbackMsg`
- 消费者: `LoanCommonConsumer.loanArchRollback()`
- 并发: concurrency=3, max-concurrency=5, prefetch=5
- 消息体: `LoanArchRollbackMsg { uid, orderNo }`

**回滚流程**:
1. 从 HBase 查询归档数据 (`getByColumn` by billNo)
2. 校验 HBase 中数据存在，否则抛异常
3. 检查 MySQL 中 `cls_loan` 是否还存在:
   - **存在**: 说明未删除，打日志直接返回
   - **不存在**: 执行回滚写回
4. 从 HBase 第一条记录恢复 loan 级数据:
   - `ClsLoan`（archTable 置 null）-> 通过 `WithAssignedId` 策略写入 MySQL（保留原始主键）
   - `ClsLoanTag`, `ClsLoanReg`, `ClsLoanDef`, `ClsLoanExt` -> 写入 MySQL
   - `ClsLoanAcct` -> **账单制(Z)跳过**，其他写入 MySQL
5. 遍历所有记录恢复 term 级数据:
   - `ClsTerm`, `ClsTermTag`, `ClsTermExt` -> 写入 MySQL
6. 收集所有 termId，调用 `hbaseService.deleteBatch()` 删除 HBase 归档数据
7. 异常处理: 捕获后打 warn 日志（MQ 入口不重试）

**关键设计**: 使用 `LoanInfoWithAssignedIdMapping`（MapStruct）将 HBase 反序列化的实体转为 `WithAssignedId` 版本，确保 `persist` 时使用原始主键而非自增 ID。

---

## 五、归档数据查询设计

归档后业务查询对调用方透明，查询服务自动路由 MySQL 或 HBase。

### 5.1 查询路由策略

```
业务查询请求
    │
    ▼
┌─────────────────────┐
│ 是否命中灰度开关？     │
│ (uid前缀灰度 or       │
│  isArchUser)          │
└──────┬──────┬────────┘
       │Y     │N
       ▼      ▼
  查MySQL+HBase  仅查MySQL
```

### 5.2 各查询服务的归档支持

| 查询服务 | 归档判断方式 | HBase 查询维度 | 灰度控制 |
|---------|------------|---------------|---------|
| **ClsLoanQueryService** | `isArchUser(uid)` + loanStatus含结清态 | billNo / cusOrderNo / uid | uid灰度 + archUser表 |
| **ClsTermQueryService** | `clsLoan.archTable != null` + `termArchGraySwitch` | billNo / termId | 灰度总开关 |
| **TnqStmtDetailQueryService** | `stmtDetailQueryArch`开关 + uid前缀灰度 + 账单日期范围 | 通过ClsLoanQueryService间接查询 | 多层灰度 |
| **ClsLoanCountQueryService** | 同ClsLoanQueryService | uid / billNos | archUser表 |
| **ClsLoanAcctQueryService** | 同上 | uid | archUser表 |

### 5.3 HBase 查询参数配置

通过 `loancore_hbase_cfg` 动态配置（confplus）:

| 参数 | 默认值 | 说明 |
|------|--------|------|
| `defaultColumnQuerySize` | 1000 | 按列查询最大条数（billNo/cusOrderNo维度） |
| `defaultUidQuerySize` | 10000 | 按uid查询最大条数 |
| `maxWaitTIme` | 2秒 | HBase查询超时时间 |

---

## 六、快照归档（补充流程）

独立于订单归档，用于归档 `cls_loan_snapshot` 表。

| 步骤 | archType | detail 状态 | 操作 |
|------|---------|------------|------|
| 归档快照 | ARCH_LOAN_SNAPSHOT | INIT -> SYNC | 读MySQL `cls_loan_snapshot` -> 写HBase `cls_loan_snapshot_arch_info`（RowKey=billNo） |
| 删除快照 | DELETE_ARCHED_LOAN_SNAPSHOT | SYNC -> SUCCESS | 校验HBase -> 删除MySQL `cls_loan_snapshot` |

---

## 七、运维操作手册

### 7.1 完整执行步骤

| 序号 | 操作 | Job | 说明 |
|:---:|------|-----|------|
| 1 | 准备待归档数据 | - | Dataphin产出 `ads_app_recon_loan_arch_data_coolingtower_today`，每批最多300w |
| 2 | 同步数据到客户账 | `dataMigrateJob` | dataSource=DP，完成后 task=SUCCESS, detail=INIT |
| 3 | 归档订单到HBase | `archLoanInfoJob` (archLoanInfoTrigger) | 建议暂停其他trigger，完成后 detail=PROCESSING |
| 4 | 归档用户标记 | `archLoanInfoJob` (archUserTrigger) | 写入loan_arch_user，完成后 detail=SYNC |
| 5 | 删除MySQL源数据 | `archLoanInfoJob` (deleteArchUserTrigger) | 校验后删除，完成后 detail=SUCCESS |
| 6 | 回滚（按需） | `archLoanInfoJob` (ROLLBACK) | 传入billNos列表 |

### 7.2 注意事项

- **执行顺序**: 严格按 Step 2 -> 3 -> 4 -> 5 顺序执行，每步依赖前一步的 detail 状态
- **插队执行**: 修改 `data_migrate_task.updated_at` 为最新时间即可（查询逻辑取 `ORDER BY updated_at DESC LIMIT 1`）
- **HBase 磁盘**: 归档前确认 HBase 磁盘充足，不足需运维提工单
- **资源隔离**: 建议执行期间暂停其他 trigger，避免调度资源抢占
- **数据量控制**: 每批不超过 300w 行（OSS 下载文件上限 100 个）
- **分片支持**: 可通过 `shardingTotal`/`shardingItem` 参数多实例并行执行

### 7.3 异常处理

| 场景 | 处理方式 |
|------|---------|
| 单条归档失败 | detail标记为FAILED，不影响其他记录；排查后可手动修复重新触发 |
| HBase写入超时 | 幂等设计保证重跑安全 |
| 回滚时MySQL中已有数据 | 打日志跳过，不重复写入 |
| MQ回滚消息消费失败 | 打warn日志，不自动重试（依赖RabbitMQ retry advice） |

---

## 八、类图关系

```
ArchLoanInfoJob (@JobInfo)
  │
  ├─> LoanArchProcessService (流程编排)
  │     ├─> LoanArchService (订单归档核心)
  │     │     ├─> HbaseService (HBase读写)
  │     │     ├─> LoanArchUserService (归档用户管理)
  │     │     ├─> ClsTermQueryService (分期查询,含归档表)
  │     │     └─> LoanInfoWithAssignedIdMapping (实体转换)
  │     │
  │     └─> LoanSnapshotArchService (快照归档)
  │           └─> HbaseService
  │
  └─> DataMigrateTaskService (任务/明细状态管理)

LoanCommonConsumer (MQ消费)
  └─> LoanArchService.rollbackLoanInfo()

DataMigrateJob (@JobInfo)
  └─> DataMigrateService
        └─> DPDataMigrateService (Dataphin数据导入)
```

---

## 九、关键代码入口索引

| 组件 | 文件路径 |
|------|---------|
| 归档Job入口 | `loancorejob/.../datamigrate/ArchLoanInfoJob.java` |
| 数据导入Job | `loancorejob/.../datamigrate/DataMigrateJob.java` |
| 流程编排 | `cls-own-batch/.../datamigrate/arch/LoanArchProcessService.java` |
| 归档核心逻辑 | `cls-own-batch/.../datamigrate/arch/LoanArchService.java` |
| 快照归档 | `cls-own-batch/.../datamigrate/arch/LoanSnapshotArchService.java` |
| 归档用户管理 | `cls-own-batch/.../datamigrate/arch/LoanArchUserService.java` |
| HBase操作 | `cls-base-facility/.../hbase/HbaseService.java` |
| HBase表模型 | `cls-base-facility/.../hbase/table/ClsTermArchInfo.java` |
| HBase快照表模型 | `cls-base-facility/.../hbase/table/ClsLoanSnapshotArchInfo.java` |
| MQ消费者 | `cls-own-batch/.../message/LoanCommonConsumer.java` |
| MQ配置 | `loancorejob/.../config/message-context.xml` |
| 任务/明细管理 | `cls-own-batch/.../datamigrate/DataMigrateTaskService.java` |
| Job入参 | `cls-own-batch/.../datamigrate/bo/ClsLoanArchExternalData.java` |
| 归档类型枚举 | `cls-own-batch/.../datamigrate/enums/ArchType.java` |
| 任务类型枚举 | `cls-own-batch/.../datamigrate/enums/TaskType.java` |
| HBase配置 | `cls-base-facility/.../config/HbaseConfig.java` |
