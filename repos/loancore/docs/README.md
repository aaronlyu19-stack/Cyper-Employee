# loancore 知识库

> 用于 AI Agent 理解 loancore 系统的知识文档

## 功能文档索引

> **业务主体说明**:
> - 带 `(标准)` 后缀的功能 → 小贷 / 中禾信 主体
> - 不带 `(标准)` 后缀的功能 → 还呗体系

| 功能 | 逻辑文档 | 接口文档 | 业务主体 | 说明 |
|------|---------|---------|---------|------|
| 还款锁单 | current/还款.md | current/还款接口.md | 还呗 | TfmRepayPlansContoller.repayApply() |
| 还款入账 | current/还款.md | current/还款接口.md | 还呗 | RepayController.repayIncome() |
| 还款解锁 | current/还款.md | current/还款接口.md | 还呗 | TfmCancleRepayPlansContoller.TfcRepay() |
| 借据查询 | current/借据查询.md | current/借据查询接口.md | 还呗 | TnqBillController.tnqBill() |
| 合同查询 | current/借据查询.md | current/借据查询接口.md | 还呗 | ContractContoller.tnqContract() |
| 交易查询 | current/交易查询.md | current/交易查询接口.md | 还呗 | OrderContoller.tnqOrder() |
| 退款记账 | current/退款记账.md | current/退款记账接口.md | 还呗 | RefundContoller.TfcRepay() |
| 借款提交 | current/借款.md | current/借款接口.md | 还呗 | SetupWithdrawContoller.tfdSetupWithdraw() |
| 借款入账 | current/借款.md | current/借款接口.md | 还呗 | PpsyncContoller.tfbPPSyn() |
| 调账 | current/调账.md | current/调账接口.md | 还呗 | TfbTxnAdjRegContoller.TfcRepay() |
| 配置 | current/配置.md | current/配置接口.md | 还呗 | ProductContoller.tnqProductGroup() |
| 退货 | current/退货.md | current/退货接口.md | 还呗 | RefundContoller.TfcRepay() |
| 异常 | current/异常.md | current/异常接口.md | 还呗 | AutoFixController.autoFixPreCutTag() |
| 账单查询 | current/账单.md | current/账单接口.md | 还呗 | StmtQueryContoller.TfcRepay() |
| 账单明细查询 | current/账单.md | current/账单接口.md | 还呗 | StmtQueryContoller.stmtDetailQuery() |
| 默认分期查询 | current/账单.md | current/账单接口.md | 还呗 | TNQDefaultLoanTermContoller.tnqDefaultLoanTerm() |
| 默认分期设置 | current/账单.md | current/账单接口.md | 还呗 | TNQDefaultLoanTermContoller.tnqDefaultLoanTermChange() |
| 账单日查询 | current/账单.md | current/账单接口.md | 还呗 | BillDayContoller.tnqBillDay() |
| 日切(还呗) | current/日切-还呗.md | 无 | 还呗 | clsDailyJob 批处理 |
| 推送台账(还呗) | current/推台账-还呗.md | 无 | 还呗 | clsLedgerJob 批处理 |
| 信贷账户开户(标准) | current/信贷账户开户(标准).md | current/信贷账户开户(标���)接口.md | 小贷/中禾信 | AccountController.openAccount |
| 借款入账(标准) | current/借款入账(标准).md | current/借款入账(标准)接口.md | 小贷/中禾信 | LendController.lendIncome |
| 还款入账(标准) | current/还款入账(标准).md | current/还款入账(标准)接口.md | 小贷/中禾信 | RepayController.repayIncome |
| 资金账-还款入账(标准) | current/资金账-还款入账(标准).md | current/资金账-还款入账(标准)接口.md | 小贷/中禾信 | FundRepayController.fundRepayIncome |
| 借款试算(标准) | current/借款试算(标准).md | current/借款试算(标准)接口.md | 小贷/中禾信 | LendController.lendTrial |
| 还款申请(标准) | current/还款申请(标准).md | current/还款申请(标准)接口.md | 小贷/中禾信 | RepayController.repayApply |
| 还款解锁(标准) | current/还款解锁(标准).md | current/还款解锁(标准)接口.md | 小贷/中禾信 | RepayController.repayClear |
| 还款试算(标准) | current/还款试算(标准).md | current/还款试算(标准)接口.md | 小贷/中禾信 | RepayController.repayTrial |
| 资金账-还款申请(标准) | current/资金账-还款申请(标准).md | current/资金账-还款申请(标准)接口.md | 小贷/中禾信 | FundRepayController.fundRepayApply |
| 资金账-还款解锁(标准) | current/资金账-还款解锁(标准).md | current/资金账-还款解锁(标准)接口.md | 小贷/中禾信 | FundRepayController.fundRepayClear |
| 资金账-还款入账-应结(标准) | current/资金账-还款入账-应结(标准).md | current/资金账-还款入账-应结(标准)接口.md | 小贷/中禾信 | FundRepayController.fundRepaySchdActualIncome |
| 还款入账明细查询(标准) | current/还款入账明细查询(标准).md | current/还款入账明细查询(标准)接口.md | 小贷/中禾信 | RepayController.repayIncomeQuery |
| 上报借据号查询(标准) | current/上报借据号查询(标准).md | current/上报借据号查询(标准)接口.md | 小贷/中禾信 | ReportQueryController.queryReportOrder |
| 日切状态查询(标准) | current/日切状态查询(标准).md | current/日切状态查询(标准)接口.md | 小贷/中禾信 | DailyCutController.queryDailyCutStatus |
| 扣款记账(标准) | current/扣款记账(标准).md | current/扣款记账(标准)接口.md | 小贷/中禾信 | DeductController.deductIncome |
| 文件入账通知(标准) | current/文件入账通知(标准).md | current/文件入账通知(标准)接口.md | 小贷/中禾信 | FileIncomeController.fileIncomeNotice |
| 资金借款入账(标准) | current/资金借款入账(标准).md | current/资金借款入账(标准)接口.md | 小贷/中禾信 | FundLendController.fundLendIncome |
| 对资放款成功借据查询(标准) | current/对资放款成功借据查询(标准).md | current/对资放款成功借据查询(标准)接口.md | 小贷/中禾信 | FundLoanQueryController.loanInfoQuery |
| 对资放款成功子借据查询(标准) | current/对资放款成功子借据查询(标准).md | current/对资放款成功子借据查询(标准)接口.md | 小贷/中禾信 | FundLoanQueryController.subLoanInfoQuery |
| 分页查询放款借据(标准) | current/分页查询放款借据(标准).md | current/分页查询放款借据(标准)接口.md | 小贷/中禾信 | LoanQueryController.lendLoanQuery |
| 对客放款成功借据查询(标准) | current/对客放款成功借据查询(标准).md | current/对客放款成功借据查询(标准)接口.md | 小贷/中禾信 | LoanQueryController.loanInfoQuery |
| 对客出让记录查询(标准) | current/对客出让记录查询(标准).md | current/对客出让记录查询(标准)接口.md | 小贷/中禾信 | LoanQueryController.loanTagQuery |
| 对客放款成功子借据查询(标准) | current/对客放款成功子借据查询(标准).md | current/对客放款成功子借据查询(标准)接口.md | 小贷/中禾信 | LoanQueryController.subLoanInfoQuery |
| 借款费率试算(标准) | current/借款费率试算(标准).md | current/借款费率试算(标准)接口.md | 小贷/中禾信 | LendController.lendRateTrial |
| 查询凭证记录(标准) | current/查询凭证记录(标准).md | current/查询凭证记录(标准)接口.md | 小贷/中禾信 | LoanController.certificateQuery |
| 创建凭证同步任务(标准) | current/创建凭证同步任务(标准).md | current/创建凭证同步任务(标准)接口.md | 小贷/中禾信 | LoanController.createCertificateSyncTask |
| 放款成功借据查询(标准) | current/放款成功借据查询(标准).md | current/放款成功借据查询(标准)接口.md | 小贷/中禾信 | LoanController.lentLoanQuery |
| 用户注销流程贷款摘要查询(标准) | current/用户注销流程贷款摘要查询(标准).md | current/用户注销流程贷款摘要查询(标准)接口.md | 小贷/中禾信 | LoanController.loanSummaryForCancellation |
| 账务同步(标准) | current/账务同步(标准).md | current/账务同步(标准)接口.md | 小贷/中禾信 | LoanController.syncLoan |

## 文档结构（8 维度）

> 每个文档有明确的职责边界，避免内容交叉重复。

| 文件 | 维度 | 优先级 | 必须 | 职责（写什么） | 不写什么 |
|------|------|--------|------|--------------|---------|
| `overview.md` | 2.1 系统概览 | P0 | 是 | 系统定位、职责边界、上游系统清单、数据规模快照 | 技术选型详情（→ technical-architecture）；接口清单（→ README 功能索引）；降级策略（→ constraints） |
| `structure.md` | 2.2 系统结构 | P0 | 是 | 18 模块划分、新旧包结构、依赖关系图 | 分层职责定义（→ technical-architecture）；架构模式（→ technical-architecture）；编码规范（→ coding-baseline） |
| `technical-architecture.md` | 2.3 技术架构 | P1 | 是 | 分层架构、DDD + 三层并存、策略模式、JPA+MyBatis 双模式、Spring Batch | 分库分表规则（→ constraints）；完整实现代码（→ reference-cases）；编码 Do/Don't（→ coding-baseline） |
| `business-model.md` | 2.4 业务模型 | P1 | 是 | 领域模型 ER 图、3 个状态机、借款/还款/日切流程、领域不变量 | 表字段定义（→ data-relationships）；系统级业务规则（→ constraints） |
| `data-relationships.md` | 2.5 数据关系 | P1 | 是 | 45+ 表清单（含数据量）、ER 图、分库分表策略、MCP 查询示例 | 领域关系图（→ business-model）；DDL 变更规则（→ constraints） |
| `constraints.md` | 2.6 约束 | P2 | 否 | 分库规则、状态机约束、技术债、外部依赖限制、性能/容量约束 | 编码规范（→ coding-baseline）；表结构（→ data-relationships） |
| `coding-baseline.md` | 2.7 编码基线 | P2 | 否 | 命名规范、异常处理（ExceptionUtils）、MapStruct 用法、测试策略 | 完整业务案例（→ reference-cases）；分层职责定义（→ technical-architecture） |
| `reference-cases.md` | 2.8 参考案例 | P2 | 否 | Processor 链模式、双 ORM 访问、DDD 调用路径、最佳实践 | 规范级 Do/Don't（→ coding-baseline）；架构模式定义（→ technical-architecture） |

## 部门规范引用

> 以下部门级规范适用于本系统，系统文档遵循"只记录差异"原则。

- [编码规范](standards/coding.md) — 命名、异常、日志、Lombok、MapStruct
- [数据库规范](standards/database.md) — 表结构、索引、DDL 变更
- [API 规范](standards/api.md) — 接口设计、版本管理
- [标准工程结构](standards/project-structure.md) — 模块划分、包结构
- [反模式](standards/anti-patterns.md) — 常见陷阱与优化
- [系统集成模式](architecture/integration-patterns.md) — Feign / RabbitMQ / Kafka
- [环境配置](architecture/environments.md) — 环境清单、发布流程
