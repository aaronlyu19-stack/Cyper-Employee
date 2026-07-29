# 参考案例

> **维度 2.8**：典型业务场景的完整实现示例
>
> **本文档职责**：展示完整的业务场景实现（从 Controller 到 DAO 的完整调用链），帮助 AI 理解"一个功能是怎么串起来的"
>
> **不在本文档范围**：编码规范（Do/Don't） → `coding-baseline.md`；扩展机制 → `coding-baseline.md`

---

## 典型实现案例

### 案例 1：用户支付（代扣）— 核心写操作 + 渠道路由

**场景**：用户发起协议支付扣款，系统通过决策流选择渠道，创建交易订单并调用三方支付渠道完成扣款。

> 详见 [current/代扣.md](current/代扣.md)

**调用链**：

```
PaymentController.asyncUserPayV2(UserPayFormReq)
  → UserPayService.asyncUserPayV2()
    → 参数校验（validator.validateWarn）
    → DecisionService / BizFlow 执行渠道路由决策
    → PayChannel 渠道适配器调用三方接口
    → 创建 PaymentTrans 订单记录
    → 创建 TransLog 交易流水
    → 返回交易结果（SUCCESS/FAILED/UNKNOWN）
```

**设计要点**：
- 渠道路由通过蚁盾决策流动态选择，兜底配置 `channelRouterConfig.contractSign`
- 支持渠道轮询：首选渠道失败后自动切换下一渠道（`channelPollingConfig.contractSign` 控制最大重试次数）
- 交易结果三态（SUCCESS/FAILED/UNKNOWN），UNKNOWN 状态需异步查询确认
- 金额单位为分（bigint），避免浮点精度问题

---

### 案例 2：签约绑卡 — 两步操作 + 渠道适配

**场景**：用户绑卡分两步完成：预绑卡（发送短信验证码）→ 确认绑卡（验证码校验完成签约）。

> 详见 [current/签约管理.md](current/签约管理.md)

**调用链**：

```
Step 1: ValidationController.preValidationCardV2(PreValidationForm)
  → ValidationService.preValidationCardV2()
    → 银行卡信息校验
    → CardDelegator 查询卡 BIN
    → 渠道路由选择签约渠道
    → 渠道适配器发送签约短信
    → 保存 SignContractNoLog（pre_status = SUCCESS）
    
Step 2: ValidationController.doValidationCard(DoValidationForm)
  → ValidationService.doValidationCard()
    → 查询 SignContractNoLog 获取预绑卡记录
    → 渠道适配器验证短信验证码
    → 保存/更新 PaymentContractInfo 签约信息
    → 更新 SignContractNoLog（status = SUCCESS）
```

**设计要点**：
- 两步操作通过 `pre_trans_serial` 关联，Step 2 依赖 Step 1 的记录
- 渠道适配通过 `@SupportChannelService` 注解标记，运行时按渠道类型查找
- 手机号变更重签约由配置 `SIGN_CONTRTACT_REPEAT_CHANGE_MOBILE` 控制
- 灰度开关 `SIGN_CONTRACT_SEARCH_SUCCESS_SIGN_CONTRACT_GRAY_UID` 控制签约查询数据源

---

### 案例 3：商户号配置变更 — BPM 审批流

**场景**：管理员修改商户号配置（如密钥、证书），需提交 BPM 审批流程，审批通过后配置生效。

> 详见 [current/商户号配置.md](current/商户号配置.md)

**调用链**：

```
MerchantConfigController.updateMerchantConfig(UpdateMerchantForm)
  → MerchantConfigService.updateMerchantConfig()
    → 校验商户号是否存在
    → 检查 BPM 并发（同一商户号不允许多个未完成流程）
    → paymentSwitchConfig.getBpmSwitch() 判断是否走审批
      → true: 创建 BpmTrans 记录，提交 BPM 工单
      → false: 直接更新 MerchantId 配置
    → 敏感字段加密存储（merchant_config_encrypt）
```

**设计要点**：
- BPM 流程开关由 `@AppConf` 配置控制，可在线开关
- 并发控制：同一商户号不允许同时存在多个未完成的 BPM 流程
- 版本号（edition）用于乐观锁控制
- 商户配置中的敏感信息（密钥、证书）通过 KMS 加密存储
- 查询详情时对敏感字段脱敏返回

---

### 案例 4：交易结果查询 — 多主体分片数据路由

**场景**：查询支付交易结果，需根据业务主体（还呗/小贷）路由到不同的分片表。

> 详见 [current/交易结果查询.md](current/交易结果查询.md)

**调用链**：

```
PaymentController.searchLogV2(SearchLogV2Form)
  → SearchLogService.searchLogV2()
    → merchPayMulEntityDataShardingTableService 判断数据路由
      → 还呗主体 → trans_log 表
      → 小贷主体 → trans_log_xd 表
    → 查询交易流水
    → 可选：合并分账信息（SEARCH_LOG_ADD_SHARE_MERCH_INFO 配置控制）
    → 返回 SearchLogResult
```

**设计要点**：
- 多主体数据通过 `merchPayMulEntityDataShardingTableService` 路由
- 小贷分片表以 `_xd` 后缀命名（payment_trans_xd、trans_log_xd、trans_share_log_xd）
- 分账信息返回由配置 `SEARCH_LOG_ADD_SHARE_MERCH_INFO` 控制
- V2 版本支持多主体查询，V1 待下线

---

## 相关文档

- [编码基线](coding-baseline.md) - 代码规范、Do/Don't 对照、扩展机制
- [技术架构](technical-architecture.md) - 架构模式
- [业务模型](business-model.md) - 状态机、业务流程
