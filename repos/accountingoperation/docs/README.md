# 账务管理(服务端) / accountingoperation 知识库

> 用于 AI Agent 理解系统的知识文档。

## 功能文档索引

| 功能 | 逻辑文档 | 接口文档 | 说明 |
|------|---------|---------|------|
| 挂销帐对账-执行对公对账 | current/挂销帐对账.md | current/挂销帐对账接口.md | 执行对公对账（清批重跑） |
| 挂销帐对账-上传网银流水校验结果查询 | current/挂销帐对账.md | current/挂销帐对账接口.md | 查询上传网银记录的校验结果 |
| 挂销帐对账-对账记录查询 | current/挂销帐对账.md | current/挂销帐对账接口.md | 分页查询对账记录，支持按类型/日期/状态过滤 |
| 挂销帐对账-上传网银流水确认 | current/挂销帐对账.md | current/挂销帐对账接口.md | 确认上传的网银流水并提交 |
| 挂销帐对账-上传网银流水 | current/挂销帐对账.md | current/挂销帐对账接口.md | 上传网银流水Excel文件并校验 |
| 工单调账-bpm审批通过校验 | current/工单调账.md | current/工单调账接口.md | 校验工单存在、状态允许、金额合理、订单信息未变化 |
| 工单调账-上传调账文件 | current/工单调账.md | current/工单调账接口.md | 上传Excel调账文件到OSS |
| 工单调账-部门查询 | current/工单调账.md | current/工单调账接口.md | 查询当前操作人所在部门 |
| 工单调账-客户-调账试算 | current/工单调账.md | current/工单调账接口.md | 客户维度调账试算，调用feecalculator计算 |
| 工单调账-客户-发起工单 | current/工单调账.md | current/工单调账接口.md | 创建工单记录、调账交易日志，发起BPM审批 |
| 工单调账-客户-查询客户订单信息 | current/工单调账.md | current/工单调账接口.md | 从TNQ查询客户订单、分期、金额明细 |
| 工单调账-客户-线下预约还款订单查询 | current/工单调账.md | current/工单调账接口.md | 查询线下预约还款订单信息 |
| 工单调账-客户-工单查询 | current/工单调账.md | current/工单调账接口.md | 根据工单号查询工单详情及调账交易日志 |
| 工单调账-客户-经办工单减免信息查询 | current/工单调账.md | current/工单调账接口.md | 查询工单减免金额、减免原因等信息 |
| 工单调账-客户-发起工单 | current/工单调账.md | current/工单调账接口.md | 客户维度发起调账工单（同客户-发起工单） |
| 挂销账-挂账BPM审批校验 | current/挂销账.md | current/挂销账接口.md | 校验工单存在、复核完成、复核差异为0 |
| 挂销账-挂账查询 | current/挂销账.md | current/挂销账接口.md | 按银行流水号/客户查询挂账记录（运营端+客户端） |
| 挂销账-获取挂账配置 | current/挂销账.md | current/挂销账接口.md | 读取Apollo配置，获取渠道展示、账户信息、销账类型等 |
| 挂销账-管控状态列表查询 | current/挂销账.md | current/挂销账接口.md | 查询管控状态枚举列表（SAGZ/SSGZ/YCGZ） |
| 挂销账-解锁编辑中状态 | current/挂销账.md | current/挂销账接口.md | 解锁溢缴款的编辑中状态（受isOpen配置控制） |
| 挂销账-删除挂账记录 | current/挂销账.md | current/挂销账接口.md | 物理删除临时挂账表记录 |
| 挂销账-挂账记录修改 | current/挂销账.md | current/挂销账接口.md | 修改挂账记录（运营端+客户端），部分场景需BPM审批 |
| 挂销账-挂销账明细查询 | current/挂销账.md | current/挂销账接口.md | 查询溢缴款明细（运营端+Ares端） |
| 挂销账-查看销账日志 | current/挂销账.md | current/挂销账接口.md | 查询销账流水日志 |
| 挂销账-临时挂账表数据查询 | current/挂销账.md | current/挂销账接口.md | 分页查询Excel上传后的临时挂账暂存数据 |
| 挂销账-挂账记录修改日志查询 | current/挂销账.md | current/挂销账接口.md | 查询修改日志，含字段描述映射和权限脱敏 |
| 挂销账-获取挂帐工单详情 | current/挂销账.md | current/挂销账接口.md | 查询工单信息、挂账流水日志、附件列表 |
| 挂销账-复核操作 | current/挂销账.md | current/挂销账接口.md | 逐条比对交易数据，更新工单状态 |
| 挂销账-挂账操作 | current/挂销账.md | current/挂销账接口.md | 确认挂账，发起BPM审批流程 |
| 挂销账-上传待挂账文件 | current/挂销账.md | current/挂销账接口.md | 上传Excel解析并写入临时挂账表 |
| 挂销账-上传挂账文件 | current/挂销账.md | current/挂销账接口.md | 上传附件到S3存储 |
| 分期信息查询 | current/订单查询.md | current/订单查询接口.md | 分期信息查询、预约分期详情查询（OP端/Ares端） |
| 订单信息查询 | current/订单查询.md | current/订单查询接口.md | 订单信息查询（OP端/Ares端） |
| 人工扣款-还款结果查询 | current/人工扣款.md | current/人工扣款接口.md | 根据客户标识查询待扣款订单信息（OP端） |
| 人工扣款-还款试算 | current/人工扣款.md | current/人工扣款接口.md | 对选定订单进行扣款试算（OP端） |
| 人工扣款-还款提交 | current/人工扣款.md | current/人工扣款接口.md | 提交人工扣款请求（OP端） |
| 人工扣款-还款记录查询 | current/人工扣款.md | current/人工扣款接口.md | 查询OP端扣款历史记录 |
| 人工扣款-贷后-还款试算 | current/人工扣款.md | current/人工扣款接口.md | Ares端一键扣款并行试算（订单+账单） |
| 人工扣款-贷后-还款提交 | current/人工扣款.md | current/人工扣款接口.md | Ares端一键扣款提交 |
| 人工扣款-贷后-还款记录查询 | current/人工扣款.md | current/人工扣款接口.md | 查询Ares端扣款历史记录 |
| 人工扣款-还享花-还款结果查询 | current/人工扣款.md | current/人工扣款接口.md | 查询还享花账单/订单信息 |
| 人工扣款-还享花-还款试算 | current/人工扣款.md | current/人工扣款接口.md | 对还享花账单/订单进行扣款试算 |
| 人工扣款-还享花-还款提交 | current/人工扣款.md | current/人工扣款接口.md | 提交还享花扣款请求 |
| 人工扣款-批量-还款提交 | current/人工扣款.md | current/人工扣款接口.md | 批量提交扣款任务，后台异步执行 |
| 人工扣款-渠道和资方下拉框查询 | current/人工扣款.md | current/人工扣款接口.md | 查询可用的渠道和资金方选项 |
| 退款-提交-挂账类 | current/退款.md | current/退款接口.md | 提交退款申请（单笔/批量/补偿），发起BPM审批 |
| 退款-审批查询-挂账类 | current/退款.md | current/退款接口.md | 查询退款单详情、支付记录、挂账凭证、附件等 |
| 退款-文件上传 | current/退款.md | current/退款接口.md | 上传退款附件到S3/OSS |
| 退款-文件下载 | current/退款.md | current/退款接口.md | 根据附件编号下载退款附件 |
| 退款-补偿退款批量文件模板下载 | current/退款.md | current/退款接口.md | 下载补偿退款批量上传Excel模板 |
| 退款-挂销账明细查询 | current/退款.md | current/退款接口.md | 查询溢缴款流水的挂销账明细，支持多维度过滤 |
| 退款-原因配置 | current/退款.md | current/退款接口.md | 获取退款一级原因分类（挂账退款/补偿退款） |
| 退款-字段脱敏 | current/退款.md | current/退款接口.md | 对身份证号、银行卡号、手机号进行脱敏处理 |
| 退款-获取退款分类 | current/退款.md | current/退款接口.md | 根据银行流水号判定退款类型（正常/异常） |
| 退款-获取操作人部门 | current/退款.md | current/退款接口.md | 查询当前操作人所属部门 |
| 退款-查询订单号上传 | current/退款.md | current/退款接口.md | 上传订单号Excel进行退款试算导出 |
| 预约线下还款-还款试算 | current/预约线下还款.md | current/预约线下还款接口.md | 预约线下还款试算（OP端/ARES端） |
| 预约线下还款-保存预约信息 | current/预约线下还款.md | current/预约线下还款接口.md | 保存预约信息（OP端/ARES端） |
| 预约线下还款-更新预约信息 | current/预约线下还款.md | current/预约线下还款接口.md | 更新预约信息或置为失效 |
| 预约线下还款-订单信息查询 | current/预约线下还款.md | current/预约线下还款接口.md | 查询用户订单信息 |
| 预约线下还款-订单分期信息查询 | current/预约线下还款.md | current/预约线下还款接口.md | 查询用户订单分期信息 |
| 预约线下还款-预约信息查询 | current/预约线下还款.md | current/预约线下还款接口.md | 分页查询预约信息 |
| 预约线下还款-预约分期信息查询 | current/预约线下还款.md | current/预约线下还款接口.md | 查询预约单分期明细 |
| 预约线下还款-贷后-还享花-账单查询 | current/预约线下还款.md | current/预约线下还款接口.md | 还享花账单/订单查询 |
| 预约线下还款-贷后-还享花-还款试算 | current/预约线下还款.md | current/预约线下还款接口.md | 还享花预约还款试算 |
| 预约线下还款-贷后-还享花-预约信息保存 | current/预约线下还款.md | current/预约线下还款接口.md | 还享花预约信息保存 |
| 预约线下还款-贷后-挂销账明细查询 | current/预约线下还款.md | current/预约线下还款接口.md | ARES端挂销账明细查询 |
| 预约线下还款-贷后-订单信息查询 | current/预约线下还款.md | current/预约线下还款接口.md | ARES端订单信息查询 |
| 预约线下还款-贷后-还款试算 | current/预约线下还款.md | current/预约线下还款接口.md | ARES端还款试算 |
| 预约线下还款-贷后-保存订单预约信息 | current/预约线下还款.md | current/预约线下还款接口.md | ARES端保存订单预约信息 |
| 预约线下还款-贷后-预约信息查询 | current/预约线下还款.md | current/预约线下还款接口.md | ARES端预约信息查询 |
| 预约线下还款-贷后-预约分期信息查询 | current/预约线下还款.md | current/预约线下还款接口.md | ARES端预约分期信息查询 |
| 预约线下还款-还享花-账单信息查询 | current/预约线下还款.md | current/预约线下还款接口.md | OP端还享花账单信息查询 |
| 预约线下还款-还享花-预约信息保存 | current/预约线下还款.md | current/预约线下还款接口.md | OP端还享花预约信息保存 |
| 预约线下还款-还享花-还款试算 | current/预约线下还款.md | current/预约线下还款接口.md | OP端还享花还款试算 |

## 文档结构（8 维度）

> 每个文档有明确的职责边界，避免内容交叉重复。

| 文件 | 维度 | 优先级 | 必须 | 职责（写什么） | 不写什么 |
|------|------|--------|------|--------------|---------|
| `overview.md` | 2.1 系统概览 | P0 | 是 | 系统定位、职责边界、上游系统清单（名称/用途/调用方式）、数据规模快照 | 技术选型详情（→ technical-architecture）；接口清单（→ README 功能索引）；降级策略（→ constraints） |
| `structure.md` | 2.2 系统结构 | P0 | 是 | 模块目录、包层级、依赖关系 | 分层职责定义（→ technical-architecture）；架构模式（→ technical-architecture）；编码规范（→ coding-baseline） |
| `technical-architecture.md` | 2.3 技术架构 | P1 | 是 | 技术选型详情、分层架构（含各层职责定义）、架构模式（伪代码级说明）、数据访问策略 | 分库分表规则（→ constraints）；完整实现代码（→ reference-cases）；编码 Do/Don't（→ coding-baseline） |
| `business-model.md` | 2.4 业务模型 | P1 | 是 | 领域实体关系（不含字段）、状态机、业务流程、领域不变量（与实体状态直接相关的约束） | 表字段定义（→ data-relationships）；系统级业务规则（→ constraints） |
| `data-relationships.md` | 2.5 数据关系 | P1 | 是 | 表清单、完整 ER 图（含字段）、数据字典、分库分表策略、数据生命周期 | 领域关系图（→ business-model）；DDL 变更规则（→ constraints） |
| `constraints.md` | 2.6 约束 | P2 | 否 | 性能/容量约束、系统级业务规则、上游系统约束与降级策略、DDL 变更规则、合规要求、技术债 | 编码规范（→ coding-baseline）；表结构（→ data-relationships） |
| `coding-baseline.md` | 2.7 编码基线 | P2 | 否 | 命名规范、Do/Don't、扩展机制、测试策略 | 完整业务案例（→ reference-cases）；分层职责定义（→ technical-architecture） |
| `reference-cases.md` | 2.8 参考案例 | P2 | 否 | 完整业务场景的调用链示例（含可运行代码） | 规范级 Do/Don't（→ coding-baseline）；架构模式定义（→ technical-architecture） |

## 部门规范引用

> 系统文档遵循"只记录差异"原则——通用规则由部门规范定义，系统文档仅记录与标准的偏差。

- [编码规范](standards/coding.md) — 命名、异常、日志、Lombok、MapStruct
- [数据库规范](standards/database.md) — 表结构、索引、DDL 变更
- [API 规范](standards/api.md) — 接口设计、版本管理
- [标准工程结构](standards/project-structure.md) — 模块划分、包结构
- [反模式](standards/anti-patterns.md) — 常见陷阱与优化
- [系统集成模式](architecture/integration-patterns.md) — Feign / RabbitMQ / Kafka
- [环境配置](architecture/environments.md) — 环境清单、发布流程