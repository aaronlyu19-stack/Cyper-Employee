# fundcore 系统文档索引

## 系统文档（8 维度）

| 文件 | 维度 | 说明 |
|------|------|------|
| [overview.md](overview.md) | 系统概览 | 系统定位、核心能力、技术栈 |
| [structure.md](structure.md) | 系统结构 | 模块划分、包结构、控制器列表 |
| [technical-architecture.md](technical-architecture.md) | 技术架构 | 分层设计、动态数据源路由、外部集成 |
| [business-model.md](business-model.md) | 业务模型 | 领域模型、状态机、业务规则 |
| [data-relationships.md](data-relationships.md) | 数据关系 | 表结构、数据字典、多租户分库 |
| [constraints.md](constraints.md) | 约束 | 技术约束、业务约束、变更规则 |
| [coding-baseline.md](coding-baseline.md) | 编码基线 | 本系统个性化编码约定 |
| [reference-cases.md](reference-cases.md) | 参考案例 | 典型流程实现、常见错误 |

## 功能接口文档索引

| 功能 | 逻辑文档 | 接口文档 | 说明 |
|------|---------|---------|------|
| 还款试算 | [还款.md](current/还款.md) | [还款接口.md](current/还款接口.md) | BankAppController.repayTrial() |
| 预还款试算 | [还款.md](current/还款.md) | [还款接口.md](current/还款接口.md) | BankAppController.preRepay() |
| 还款提交 | [还款.md](current/还款.md) | [还款接口.md](current/还款接口.md) | BankAppController.repay() |
| 还款结果查询 | [还款.md](current/还款.md) | [还款接口.md](current/还款接口.md) | RepayPendingController.queryRepayStatus() |
| 查询订单信息 | [查询订单信息.md](current/查询订单信息.md) | [查询订单信息接口.md](current/查询订单信息接口.md) | RepayPendingController.getStageOrder() |
| 调价接口 | [调额调价流程.md](current/调额调价流程.md) | [调额调价流程接口.md](current/调额调价流程接口.md) | BankAppController.adjustCreditLimit() |
| 结清证明申请 | [凭证流程.md](current/凭证流程.md) | [凭证流程接口.md](current/凭证流程接口.md) | BankAppController.applySettleCert() |
| 结清证明查询 | [凭证流程.md](current/凭证流程.md) | [凭证流程接口.md](current/凭证流程接口.md) | BankAppController.querySettleCert() |
| 接收文件转移通知 | [凭证流程.md](current/凭证流程.md) | [凭证流程接口.md](current/凭证流程接口.md) | BankAppController.receiveFileMoveNotify() |
| 申请资方凭证 | [凭证流程.md](current/凭证流程.md) | [凭证流程接口.md](current/凭证流程接口.md) | CertIssueController.applyFundCert() |
| 凭证获取 | [凭证流程.md](current/凭证流程.md) | [凭证流程接口.md](current/凭证流程接口.md) | CertIssueController.certQuery() |
| 执行凭证拉取 | [凭证流程.md](current/凭证流程.md) | [凭证流程接口.md](current/凭证流程接口.md) | CertIssueController.pullCertFile() |
| 根据日期转移凭证文件 | [凭证流程.md](current/凭证流程.md) | [凭证流程接口.md](current/凭证流程接口.md) | CertIssueController.transferCertByBizDate() |
| 客户信息变更 | [客户信息变更.md](current/客户信息变更.md) | [客户信息变更接口.md](current/客户信息变更接口.md) | BankAppController.receiveCustomerInfoChange() |
| 身份证影像变更 | [客户信息变更.md](current/客户信息变更.md) | [客户信息变更接口.md](current/客户信息变更接口.md) | BankAppController.receiveIdCardPhotoChange() |
| 提审接口 | [小贷提审流程.md](current/小贷提审流程.md) | [小贷提审流程接口.md](current/小贷提审流程接口.md) | FocusLoanAppController.submitCredit() |
| 放款申请 | [放款核心流程.md](current/放款核心流程.md) | [放款核心流程接口.md](current/放款核心流程接口.md) | BankAppController.lend() |
| 借款订单查询 | [放款核心流程.md](current/放款核心流程.md) | [放款核心流程接口.md](current/放款核心流程接口.md) | BankAppController.getStageOrder() |
| 借款订单列表查询 | [放款核心流程.md](current/放款核心流程.md) | [放款核心流程接口.md](current/放款核心流程接口.md) | BankAppController.getStageOrderLists() |
| 交易状态查询 | [放款核心流程.md](current/放款核心流程.md) | [放款核心流程接口.md](current/放款核心流程接口.md) | BankAppController.queryTradeStatus() |
| 支持资方查询 | [放款核心流程.md](current/放款核心流程.md) | [放款核心流程接口.md](current/放款核心流程接口.md) | BankAppController.querySupportBank() |
| 日放款量查询 | [放款核心流程.md](current/放款核心流程.md) | [放款核心流程接口.md](current/放款核心流程接口.md) | BankAppController.queryInputItemInfo() |
| 默认卡查询 | [放款核心流程.md](current/放款核心流程.md) | [放款核心流程接口.md](current/放款核心流程接口.md) | BankAppController.getDefaultCard() |
| 协议签约状态查询 | [放款核心流程.md](current/放款核心流程.md) | [放款核心流程接口.md](current/放款核心流程接口.md) | BankAppController.isFundSigned() |
| 核心还款计划通知 | [放款核心流程.md](current/放款核心流程.md) | [放款核心流程接口.md](current/放款核心流程接口.md) | BankAppController.loanRepayPlanNotify() |
| 网关回调通知 | [放款核心流程.md](current/放款核心流程.md) | [放款核心流程接口.md](current/放款核心流程接口.md) | FundGatewayCallback.receive() |
| 信托资产查询 | [放款核心流程.md](current/放款核心流程.md) | [放款核心流程接口.md](current/放款核心流程接口.md) | TrustPlanController.queryTrustAssetId() |
| 文件操作汇总 | [文件处理.md](current/文件处理.md) | [文件处理接口.md](current/文件处理接口.md) | BankAppController.fileOperateSummary() |
| 文件网关回调 | [文件网关回调通知.md](current/文件网关回调通知.md) | [文件网关回调通知接口.md](current/文件网关回调通知接口.md) | FileGwCallback.process() |
| 同步Sparkling还款计划 | [二清流程.md](current/二清流程.md) | [二清��程接口.md](current/二清流程接口.md) | BankAppController.syncSparklingRepayPlan() |
| 获取并上传到期结算数据 | [二清流程.md](current/二清流程.md) | [二清流程接口.md](current/二清流程接口.md) | BankAppController.getAndUploadDueSettleData() |
| 分页查询还款卡单 | [资金运营.md](current/资金运营.md) | [资金运营接口.md](current/资金运营接口.md) | PendingOrderController.queryRepayPendingOrder() |
| 按流水号查询还款卡单 | [资金运营.md](current/资金运营.md) | [资金运营接口.md](current/资金运营接口.md) | PendingOrderController.getRepayPendingOrder() |
| 获取放款卡单信息 | [资金运营.md](current/资金运营.md) | [资金运营接口.md](current/资金运营接口.md) | PendingOrderController.getLendPendingOrder() |
| 入账卡单设置失败 | [资金运营.md](current/资金运营.md) | [资金运营接口.md](current/资金运营接口.md) | PendingOrderController.setIncomeOrderFailed() |
| 获取订单借款列表 | [资金运营.md](current/资金运营.md) | [资金运营接口.md](current/资金运营接口.md) | SetResultController.getOrderList() |
| 获取借款单详情 | [资金运营.md](current/资金运营.md) | [资金运营接口.md](current/资金运营接口.md) | SetResultController.getOrderDetail() |
| 获取还款记录详情 | [资金运营.md](current/资金运营.md) | [资金运营接口.md](current/资金运营接口.md) | SetResultController.getTransLog() |
| 放款卡单置失败 | [资金运营.md](current/资金运营.md) | [资金运营接口.md](current/资金运营接口.md) | SetResultController.setResult() |
| 轻资产授信卡单置失败 | [资金运营.md](current/资金运营.md) | [资金运营接口.md](current/资金运营接口.md) | SetResultController.setLightCreditFailed() |
| 手动设置还款失败 | [资金运营.md](current/资金运营.md) | [资金运营接口.md](current/资金运营接口.md) | SetResultController.setRepayResultFailed() |
| 还款分账明细查询 | [还款入账流程.md](current/还款入账流程.md) | [还款入账流程接口.md](current/还款入账流程接口.md) | BankAppController.commonRepayTrial() |
| 多订单还款申请 | [还款入账流程.md](current/还款入账流程.md) | [还款入账流程接口.md](current/还款入账流程接口.md) | BankAppController.repayLists() |
| 入账消息通知 | [还款入账流程.md](current/还款入账流程.md) | [还款入账流程接口.md](current/还款入账流程接口.md) | BankAppController.incomeNotify() |
| 批量入账消息通知 | [还款入账流程.md](current/还款入账流程.md) | [还款入账流程接口.md](current/还款入账流程接口.md) | BankAppController.incomeNotifyList() |
| 还款结果查询 | [还款入账流程.md](current/还款入账流程.md) | [还款入账流程接口.md](current/还款入账流程接口.md) | BankAppController.queryRepayStatus() |
| 还款提交 | [还款入账流程.md](current/还款入账流程.md) | [还款入账流程接口.md](current/还款入账流程接口.md) | BankAppController.repay() |
