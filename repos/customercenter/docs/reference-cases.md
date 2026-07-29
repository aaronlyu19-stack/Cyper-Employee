# 参考案例

> **维度 2.8**：典型业务场景的完整实现示例
>
> **本文档职责**：展示完整的业务场景实现（从 Controller 到 DAO 的完整调用链），帮助 AI 理解"一个功能是怎么串起来的"
>
> **不在本文档范围**：编码规范（Do/Don't） → `coding-baseline.md`；扩展机制 → `coding-baseline.md`

---

## 典型实现案例

> 每个案例应展示完整业务场景的调用链，包含关键代码片段和设计要点。
> 规范级别的 Do/Don't 对照不放在这里，请参考 [编码基线](coding-baseline.md)。

### 案例 1：客户两阶段创建（核心写操作）

**场景**：用户进件时预创建客户（preCreate），授信通过后正式创建（create），实现客户全量信息入库。

> 详见 [current/客户信息管理.md](current/客户信息管理.md)

**调用链**：

```
CustomerController.preCreate(CustomerPreCreateReq)
  → CustomerServiceImpl.preCreate()
    → CustomerMainService.findCustomerNotCache()    // 幂等检查
    → CustomerVerify.customerPreCreateVerify()       // 校验链
    → CustomerMainService.createCustomer()           // 创建主信息（INIT 状态）
    → CustomerChannelService.createCustomerChannelInfo()
    → CustomerContactService.createCustomerMobileHandle()

CustomerController.create(CustomerCreateReq)
  → CustomerSnapshotService.executeWithLockAndRecordLog()  // 分布式锁 + 快照
    → CustomerServiceImpl.create()
      → CustomerMainService.createCustomerMainInfo()       // 完整主信息
      → CustomerChannelService.createCustomerChannelInfo() // 渠道信息
      → CustomerContactService.createCustomerContactInfo() // 联系人
      → CustomerContactService.createCustomerAddress()     // 地址
      → CustomerWorkService.createCustomerWorkInfo()       // 工作信息
      → createCustomerHash()                               // 哈希信息
      → CardService.dealCardRealName()                     // 卡实名
      → CustomerEducationService.saveCustomerEducation()   // 学历
```

**关键实现**：

```java
// Phase 1: preCreate - 幂等的预创建
@Override
public String preCreate(CustomerPreCreateReq req) {
    // 查询是否已存在，存在则直接返回（幂等）
    final CustomerMainInfo customer = customerMainService.findCustomerNotCache(req.getUid(), req.getCustomerNo());
    if (customer != null) {
        return customer.getCustomerNo();
    }
    // 校验 → 创建主信息 → 渠道信息 → 手机号
    customerVerify.customerPreCreateVerify(req);
    final CustomerMainInfo mainInfo = customerMainService.createCustomer(customerCreateReq, CustomerRealnameStatus.INIT);
    customerChannelService.createCustomerChannelInfo(customerCreateReq);
    customerContactService.createCustomerMobileHandle(customerCreateReq);
    return mainInfo.getCustomerNo();
}

// Phase 2: create - 完整创建，带事务和分布式锁
@Override
@Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
public String create(CustomerCreateReq req) {
    // 1. 数据校验
    final CustomerMainInfo customer = customerMainService.findCustomer(req.getUid(), null);
    customerVerify.customerCreateVerify(req, customer);
    // 2. 创建主信息 → 3. 渠道 → 4. 联系人/地址 → 5. 工作信息
    final CustomerMainInfo mainInfo = customerMainService.createCustomerMainInfo(req);
    customerChannelService.createCustomerChannelInfo(req);
    customerContactService.createCustomerContactInfo(req, mainInfo);
    customerContactService.createCustomerAddress(req, mainInfo);
    customerWorkService.createCustomerWorkInfo(req);
    // 6. Hash入库 → 7. 卡实名 → 8. 学历
    createCustomerHash(req.getUid(), customerNo, req.getChannel(), ...);
    if (req.getRealnameTime() != null) {
        cardService.dealCardRealName(req.getUid(), req.getCustomerNo(), req.getCertificateNo());
    }
    return customerNo;
}
```

**设计要点**：
- **两阶段分离**：preCreate 轻量且幂等（可重复调用），create 完整且事务保护
- **校验链模式**：`CustomerVerify` 组合多个 `VerifyItem`，不同操作使用不同校验组合
- **分布式锁 + 快照**：create 通过 `executeWithLockAndRecordLog` 包裹，保证并发安全和变更追溯

---

### 案例 2：分布式锁 + 变更快照（并发控制）

**场景**：客户信息的所有写操作统一通过 `CustomerSnapshotService.executeWithLockAndRecordLog` 执行，实现分布式锁保护 + 自动变更日志记录。

**实现**：

```java
// CustomerSnapshotService - 核心包装方法
public <T> T executeWithLockAndRecordLog(Supplier<T> supplier, BaseReq req, ActionEnum action, String operator) {
    Exception exception = null;
    try {
        // Redis 分布式锁，key = CUSTOMERCENTER:CREATE:{uid}
        return LockUtil.createCustomerLock(supplier, req.getUid());
    } catch (Exception e) {
        exception = e;
        throw e;
    } finally {
        // 异步记录变更日志（ThreadLocal 保存前置快照）
        asyncChangeLog(req, action, operator, exception);
        // 刷新客户主信息缓存
        mainInfoService.flashCache(req.getUid());
    }
}

// 异步变更日志 - 捕获 ThreadLocal 快照后提交线程池
public void asyncChangeLog(BaseReq req, ActionEnum action, String operator, Exception e) {
    String requester = ParameterThreadLocal.getRequester();
    CustomerSnapshotPo snapshot = snapshotLocal.get();  // 获取前置快照
    commonThreadPoolTaskExecutor.execute(() -> saveChangeLog(req, action, operator, e, requester, snapshot));
    clear();  // 清理 ThreadLocal
}
```

**设计要点**：
- **统一入口**：所有客户写操作走同一方法，确保锁和日志不遗漏
- **前置快照**：通过 ThreadLocal 在操作前保存数据快照，操作后与新数据对比
- **异步日志**：变更日志异步写入，不影响主业务性能
- **缓存刷新**：finally 块中无论成败都刷新 Redis 缓存
- **锁粒度**：uid 级别，同一用户的写操作串行化

---

### 案例 3：客户注销多系统并发校验

**场景**：客户注销前需校验 8 个外部系统（贷款、运营工单、轻资产、退款等），全部通过后才允许注销。

> 详见 [current/客户注销管理.md](current/客户注销管理.md)

**调用链**：

```
CustomerOperationController.checkCloseCustomer(uid)
  → CustomerCloseService.checkCloseCustomer(uid)
    → executeSystemCloseCheckParallel(uid)        // 线程池并发提交
      → LoanCheckService.checkClose(uid)          // 贷款检查
      → AoTaskCheckService.checkClose(uid)        // 运营工单检查
      → LightLoanCheckService.checkClose(uid)     // 轻资产检查
      → FlashPayRefundCheckService.checkClose(uid) // 退款检查
      → ... (共 8 个)
    → handleSystemCheckResult(uid, futures)        // 收集结果
```

**关键实现**：

```java
// 初始化校验器注册表（有序 Map）
@PostConstruct
public void start() {
    checkServiceMap.put(InternalCheckSystemEnum.LOAN, loanCheckService);
    checkServiceMap.put(InternalCheckSystemEnum.AO_TASK, aoTaskCheckService);
    checkServiceMap.put(InternalCheckSystemEnum.LIGHT_LOAN, lightLoanCheckService);
    checkServiceMap.put(InternalCheckSystemEnum.FLASH_PAY_REFUND, flashPayRefundCheckService);
    checkServiceMap.put(InternalCheckSystemEnum.UNRECORDED_LEND, unrecordedLendCheckService);
    checkServiceMap.put(InternalCheckSystemEnum.OVERPAY, overPayCheckService);
    checkServiceMap.put(InternalCheckSystemEnum.VIP_BENEFIT, vipBenefitCheckService);
    checkServiceMap.put(InternalCheckSystemEnum.AUDIT_STATUS, auditStatusCheckService);
}

// 并发执行校验
private List<Future<SystemCheckResult>> executeSystemCloseCheckParallel(String uid) {
    List<Future<SystemCheckResult>> reportsFuture = new ArrayList<>();
    List<String> closeCheckSystemList = configs.getCloseCheckSystemList();  // 配置化控制
    for (Map.Entry<InternalCheckSystemEnum, CloseCheckServiceInterface> entry : checkServiceMap.entrySet()) {
        if (closeCheckSystemList.contains(entry.getKey().name())) {
            reportsFuture.add(threadPoolExecutor.submit(() -> entry.getValue().checkClose(uid)));
        }
    }
    return reportsFuture;
}

// 校验器接口
public interface CloseCheckServiceInterface {
    SystemCheckResult checkClose(String uid);
    InternalCheckSystemEnum getSystemType();
}
```

**设计要点**：
- **策略模式 + 注册表**：8 个校验器实现统一接口，`@PostConstruct` 注册到有序 Map
- **配置化控制**：通过 `closeCheckSystemList` 配置动态启停某个校验器
- **并行执行**：线程池 submit 后 Future.get() 收集结果，校验耗时取决于最慢的系统
- **强弱分离**：校验结果区分强校验（不通过则拒绝）和弱校验（仅警告）

---

### 案例 4：银行卡绑定（分布式锁 + 路由）

**场景**：客户绑定银行卡时，需要获取分布式锁（uid+cardNo 粒度），识别 CardBin，根据卡是否已存在路由到更新或新增逻辑。

> 详见 [current/绑定新卡.md](current/绑定新卡.md)

**调用链**：

```
CardController.dealPutCard(CardPutReq)
  → CardService.create(CardPutReq)
    → distributedLock.lock("CARD_LOCK:{uid}{cardNo}")
      → putCardParamsCheck(req)              // 参数校验
      → CardBinService.getCardBin()          // BIN 识别
      → CardRepo.getCardByCardNo()           // 查询已有卡
      → dealPutCard(req, cardBin, card)      // 路由
        → updateCard(card, req)              // 已存在：追加渠道
        → insertCard(req, cardBin)           // 不存在：新增
    → distributedLock.unlock()
```

**关键实现**：

```java
public ResponseData<CardPutResp> create(CardPutReq req) {
    distributedLock.lock(CARD_OPERATE_KEY + req.getUid() + req.getCardNo());
    try {
        // 1. 参数校验
        CodeEnum checkResult = putCardParamsCheck(req);
        if (Objects.nonNull(checkResult)) {
            cardChangeLogService.insertCreateFailChangeLog(req, checkResult);
            return ResponseUtil.fail(checkResult);
        }
        // 2. CardBin 识别（多主体差异化处理）
        CardBin cardBin;
        if (commonConfigs.getIsCqxdOrZhx() == 1) {
            cardBin = new CardBin();  // 小贷/中禾信使用默认 BIN
            cardBin.setCardBin("-");
        } else {
            cardBin = cardBinService.getCardBin(req.getCardNo(), req.getCardType().name(), true);
        }
        // 3. 查询已有卡 → 路由到更新或新增
        Card card = cardRepo.getCardByCardNo(req.getCardNo(), req.getUid());
        PutCardResultBo putCardResult = dealPutCard(req, cardBin, card);
        if (!CodeEnum.SUCCESS.equals(putCardResult.getResultCode())) {
            cardChangeLogService.insertCreateFailChangeLog(req, putCardResult.getResultCode());
            return ResponseUtil.fail(putCardResult.getResultCode());
        }
        return ResponseUtil.success(CardPutResp.builder().cardId(putCardResult.getCardId()).build());
    } finally {
        distributedLock.unlock(CARD_OPERATE_KEY + req.getUid() + req.getCardNo());
    }
}

// 路由：卡已存在则追加渠道，不存在则新增
private PutCardResultBo dealPutCard(CardPutReq req, CardBin cardBin, Card card) {
    if (Objects.nonNull(card)) {
        return updateCard(card, req);   // 追加渠道绑定
    } else {
        return insertCard(req, cardBin); // 新增卡记录
    }
}
```

**设计要点**：
- **分布式锁粒度**：`uid + cardNo` 级别，不同卡可并行绑定
- **幂等设计**：卡已存在时追加渠道而非报错
- **多主体适配**：通过 `isCqxdOrZhx` 配置区分数禾和小贷/中禾信的 BIN 识别逻辑
- **失败记录**：所有失败路径都通过 `cardChangeLogService.insertCreateFailChangeLog` 记录操作日志
- **ResponseUtil 统一返回**：成功和失败都通过 `ResponseUtil` 封装

---

## 相关文档

- [编码基线](coding-baseline.md) - 代码规范、Do/Don't 对照、扩展机制
- [技术架构](technical-architecture.md) - 架构模式
- [业务模型](business-model.md) - 状态机、业务流程
