# 已出让订单支持线上还款需求分析

> **文档日期**：2026-03-16
> **Wiki ID**：407808582
> **需求提交人**：吕旭东
> **所属部门**：信贷运营产品部

---

## 📋 需求概述

### 核心目标
让债转（资产出让）后的客户可以通过APP直接还款，而不需要对公还款到债转公司，提升用户体验并降低电诈风险。

### 版本历史
- **v1.0** - 2025-12-15 - 新增（吕旭东）
- **v2.0** - 2026-03-09 - 按照简化后需求新增产品文档（吕旭东）

---

## 🎯 业务背景

### 当前痛点
1. **用户体验差**：债转后的客户无法在APP中直接还款
2. **操作复杂**：需要对债转公司进行对公还款
3. **安全风险**：容易引发电诈问题

### 解决方案
参考同业做法，支持用户仍然通过APP还款，还款至债转公司在指定支付公司开具的账户中。

---

## 💼 业务价值

根据 **BR-9406**：

1. ✅ 已出让订单可按资产包维度开通线上还款功能
2. ✅ 增加用户对受让方的可信度
3. ✅ 减少用户被欺诈风险
4. ✅ 通过对资产受让方增加支付服务，提高资处流程收入

---

## 📐 实现范围

### 涉及页面
1. **借款详情页**
2. **合作机构详情页**
3. **合作机构还款支付页**

### 页面流程
详见墨刀原型：https://modao.cc/proto/4jzX2Dw1t8fbp7PR9VLC1L/sharing?view_mode=read_only&screen=rbpVCzAt3y39DY6e4

---

## 🔄 核心业务流程

### 阶段一：债权详情页面（蓝色区域）
```
用户进入还款支付页
  ↓
获取贷款资产标签
  ↓
通过 hbloan&deal 配置获取银行卡信息列表（最大限额）
  ↓
显示债权详情页面并带入借款信息
```

**关键数据**：
- 应还金额 = 剩余总徵还 - 出让订单还款成功总金额
- 还款机构Code/名称/订单号

### 阶段二：合作机构详情页（绿色区域）
```
点击合作机构详情
  ↓
查询出让信息（出让时间/机构/受让方联系方式）
  ↓
查询已出账还款记录
  ↓
返回记录列表并展示合作机构详情页
```

### 阶段三：支付页面（橙色区域）
```
查询还款记录
  ↓
查询订单还款记录
  ↓
返回记录列表
  ↓
用户点击提交
```

### 阶段四：提款流程（红色区域）
```
调用 paymentengine 绑定流程
  ↓
RE 组件还款组件参数，提供 Payment 扣款
  ↓
Payment 调用扣款 → 判断结果
  ├─ 是：RE 变更状态为'还款成功' → 跳转还款成功页
  ├─ 否（全部渠道扣款失败）→ 跳转还款失败页
  └─ 超时（超10s）→ 跳转还款处理中页面
```

---

## 🔧 技术实现要点

### 1. 前端（FE）层面
**借款详情页展示**：
- 显示默认带入借款支付页
- 应还金额 = 剩余总徵还 - 出让订单还款成功总金额
- 还款机构Code/名称/订单号

**合作机构详情**：
- 通过 hbloan&deal 配置获取银行卡信息列表
- 查询出让信息（出让时间/机构/受让方联系方式）

### 2. 后端系统（HB）层面
**hbloan&deal 系统**：
- 提供资产出让信息接口
- 同步受让方准确名称、code、出让时间及受让方联系电话

### 3. 贷后系统（Post）层面
- 支持提供订单出让机构的准确名称、code、出让时间及受让方联系电话
- 资产包是否支持线上还款的配置，由贷后业务管理

### 4. 还款引擎（RE）层面
**repayengine 系统**：
- 调用 paymentengine 绑定流程
- RE 组件还款组件参数
- RE 变更状态为'还款成功' 或 '还款失败'

### 5. 支付引擎（Pay & PE）层面
**Payment / paymentengine**：
- 提供 Payment 扣款能力
- 返回扣款结果

### 6. 客服中心（CC）层面
- 新增出让订单还款，客户可能进线咨询该类还款记录
- 需要准备相关话术和FAQ

---

## ⚙️ 特殊规则

### 不经过还款引擎的情况
- 计算还款总徵还
- 还款成功总徵还
- **不经过还款引擎 - 不支持线上还款 / 不可选**
- **不发送短信 / 不进行三方分账**
- **不让认code，允许c端发短信**

### 业务方确认事项

| 影响点 | 影响部门 | 对接人 |
|--------|----------|--------|
| 1. 针对特定出让资产包，开放App上已出让订单的线上还款<br/>2. 资产包是否支持线上还款的配置，由贷后业务管理<br/>3. 贷后业务需支持提供订单出让机构的准确名称、code、出让时间及受让方联系电话<br/>4. 本次页面改造为通用出让订单C端改造，除线上还款外其余受让方信息也由贷后接口进行同步 | - | 陆游 |
| 1. 新增出让订单还款，客户可能进线咨询该类还款记录 | - | 周云子 |

---

## 🎨 产品流程图（系统交互）

### 序列图说明

**参与系统**：
- User (App用户)
- FE (前端)
- HB (hbloan&deal)
- Post (贷后系统)
- RE (repayengine)
- PE (paymentengine)
- Pay (Payment)
- CC (客服中心)

### 主要交互流程

#### 阶段1：债权详情页（蓝色）
```sequence
User -> FE: 进入债权详情页
FE -> HB: 获取贷款资产标签
HB -> Post: 查询出让信息
Post -> HB: 返回出让信息
HB -> FE: 返回页面数据
FE -> User: 展示债权详情页（已出账状态）
```

#### 阶段2：合作机构详情页（绿色）
```sequence
User -> FE: 点击'合作机构详情'
FE -> HB: 查询还款记录
HB -> Post: 查询已出账还款记录
Post -> HB: 返回记录列表
HB -> FE: 返回记录列表
FE -> User: 展示合作机构详情页
```

#### 阶段3：支付页面（橙色）
```sequence
User -> FE: 点击'还款至合作机构'
FE -> HB: 查询还款记录
HB -> Post: 查询订单还款记录
Post -> HB: 返回记录列表
HB -> FE: 返回记录列表
FE -> User: 展示合作机构还款支付页
```

#### 阶段4：提款（红色）
```sequence
User -> FE: 点击提交
FE -> HB: 调用 paymentengine 绑定流程
HB -> RE: 查询订单还款记录
RE -> PE: 查询已出账还款记录
PE -> Pay: 调用 repayengine 发起还款
Pay -> RE: RE 组件还款组件参数，提供 Payment 扣款
RE -> Pay: 提供 Payment 扣款
Pay -> RE: 返回还款组件参数
RE -> PE: RE 变更状态为'还款成功' / '还款失败'
PE -> HB: 返回还款记录
HB -> FE: 返回页面数据
FE -> User: 跳转还款成功页 / 失败页 / 处理中页
```

---

## 📝 关键字段说明

### 借款详情页展示字段
- **应还金额** = 剩余总徵还 - 出让订单还款成功总金额
- **还款机构Code** / **名称** / **订单号**

### 出让信息字段
- 出让机构名称
- 出让机构Code
- 出让时间
- 受让方联系电话

---

## 🚨 风险与注意事项

### 业务风险
1. ✅ 资产包配置错误可能导致不应开放的订单支持线上还款
2. ✅ 受让方信息不准确可能引起用户投诉
3. ✅ 客服需要了解新功能，避免咨询应答不当

### 技术风险
1. ⚠️ 支付超时处理需要完善，避免用户重复扣款
2. ⚠️ 还款记录查询性能需要关注
3. ⚠️ 接口调用链路较长，需要做好监控和容错

### 合规风险
1. ✅ 需确保符合资产转让相关法规
2. ✅ 用户隐私数据传输需要加密
3. ✅ 受让方联系方式需要合规展示

---

## ✅ 验收标准

### 功能验收
- [ ] 已配置支持线上还款的资产包，用户可以在APP内完成还款
- [ ] 未配置支持线上还款的资产包，不展示线上还款入口
- [ ] 合作机构详情页正确展示出让信息
- [ ] 还款成功后状态正确更新
- [ ] 还款失败能正确提示用户

### 性能验收
- [ ] 页面加载时间 < 2s
- [ ] 支付接口响应时间 < 3s
- [ ] 超时10s后正确跳转处理中页面

### 兼容性验收
- [ ] iOS系统兼容性测试通过
- [ ] Android系统兼容性测试通过
- [ ] 不同网络环境下功能正常

---

## 🎨 Figma交互设计分析

### 设计文件信息
- **Figma链接**：https://www.figma.com/design/zCKgBZi3PYzmRwMBewABm6
- **分析日期**：2026-03-16

### 核心页面设计

#### 1. 借款详情页（已出让订单）

**页面状态**：
- **支持线上还款状态**（Frame 38142-4226）：显示"前往合作机构处理"按钮
- **不支持线上还款状态**（Frame 38190-561）：不显示线上还款入口

**关键UI元素**：
- 应还金额展示：¥1,090.03（大字号突出显示）
- 还款计划时间轴展示
- 合作机构信息卡片
  - 机构名称：深圳某资产管理有限公司
  - "查看详情"链接
- 底部操作按钮："前往合作机构处理"

**交互特点**：
- 清晰的视觉层级，金额信息突出
- 还款计划采用时间轴展示，直观易懂
- 合作机构信息可点击查看详情

#### 2. 合作机构详情页（Frame 38190-1170）

**页面内容**：
- 出让订单说明文案
- 受让方信息展示
  - 机构名称
  - 联系���式
  - 出让时间
- 历史还款记录列表

**交互设计**：
- 采用信息卡片���布局
- 联系方式支持一键拨打
- 还款记录按时间倒序排列
- 支持下拉刷新查看最新记录

#### 3. 还款支付页（Frame 38113-1403）

**页面布局**：
- 顶部：应还金额确认区
- 中部：还款金额输入框
  - 支持手动输入
  - 提供数字键盘
  - 实时校验输入金额
- 底部：支付方式选择
  - 银行卡列表展示
  - 显示卡号后四位
  - 标注单笔限额信息

**输入状态设计**：
- **默认状态**：灰色占位文本"请输入还款金额"
- **聚焦状态**：蓝色边框高亮，唤起数字键盘
- **错误状态**：红色边框+错误提示文案
- **成功状态**：绿色边框确认

**银行卡选择**：
- 卡片式展示，包含银行Logo
- 显示"可用"/"不可用"状态
- 标注最大限额：如"单笔限额¥50,000"
- 支持左右滑动切换

#### 4. 还款结果页

**成功页**：
- 绿色成功图标
- "还款成功"文案
- 还款金额和时间确认
- "完成"按钮返回

**失败页**：
- 红色失败图标
- "还款失败"文案
- 失败原因说明
- "重新支付"和"返回"按钮

**处理中页**：
- 加载动画
- "还款处理中"文案
- 预计处理时间提示
- "查看详情"按钮

### UI/UX设计亮点

#### 视觉设计
1. **颜色语义化**：
   - 蓝色：主操作按钮
   - 绿色：成功状态
   - 红色：错误/警告
   - 灰色：次要信息

2. **字体层级**：
   - 特大号：金额数字
   - 大号：页面标题
   - 中号：正文内容
   - 小号：辅助说明

3. **图标使用**：
   - 银行Logo增强识别度
   - 状态图标传达明确信息
   - 时间轴图标引导视觉流

#### 交互体验
1. **操作反馈**：
   - 按钮点击有明确的Loading状态
   - 输入框实时校验并提示
   - Toast提示用户操作结果

2. **异常处理**：
   - 网络异常提示重试
   - 金额校验实时反馈
   - 超时自动跳转处理中页

3. **流程引导**：
   - 清晰的步骤指示
   - 关键信息二次确认
   - 支持返回上一步

### 移动端适配

#### 响应式设计
- 适配iOS和Android主流屏幕尺寸
- 安全区域适配（刘海屏）
- 横竖屏自动切换

#### 手势交互
- 下拉刷新还款记录
- 左右滑动切换银行卡
- 长按复制还款信息

#### 键盘处理
- 数字键盘自动唤起
- 输入框自动滚动到可见区域
- 键盘收起后页面恢复

### 设计规范遵循

#### 组件复用
- 统一的Button组件
- 标准化Input组件
- 通用Toast提示组件

#### 间距规范
- 页面边距：16px
- 卡片间距：12px
- 元素内边距：8px/12px/16px

#### 圆角规范
- 按钮圆角：8px
- 卡片圆角：12px
- 输入框圆角：6px

---

## 💻 技术设计详解（hbloandeal侧）

> **设计文档**：Wiki 420957429 - REQ-34389 技术设计文档
> **JIRA**：REQ-34389
> **分析日期**：2026-03-16

### 设计前提与约束

1. **不新建Controller**：新增接口放在 `RepayPendingController`，不创建新Controller
2. **不改现有方法实现**：新增方法/接口，不修改已有方法
3. **不走BizFlow**：还款提交直接调用 repayengine 出让还款专用接口
4. **不新增数据库表**：hbloandeal 侧无数据持久化需求，所有数据通过接口聚合
5. **金额来源明确**：
   - 累计已还金额：从 repayengine 还款记录接口汇总
   - 订单待还总金额：取自系统已有订单信息
   - Themis 不返回任何金额

---

## 🔌 前端开发指南

### 一、借款详情页改造

#### 1.1 改造说明

**原有接口无变化**，返回体扩展新字段，前端需要处理新增的数据结构。

**改造文件参考**：
- 后端：`hbloandeal-repay/.../repaypagev3/LendDetailsBuildServiceImpl.java`
  - `buildButtonButton()` 方法（L251）
  - `buildHeavyRepayRemindTips()` 方法（L1250）

#### 1.2 返回体扩展字段

**接口路径**：原有借款详情接口（无变化）

**新增字段（TypeScript类型定义）**：

```typescript
interface LendRepayDetailV2Resp {
  // ... 原有字段保持不变

  // ========== 新增字段 ==========

  // 出让订单信息（当订单为SOLD状态且开关开启时返回）
  soldOrderInfo?: {
    soldTo: string;              // 受让方机构名称
    soldToCode: string;          // 受让方机构Code
    soldTime: string;            // 出让时间（格式：YYYY-MM-DD）
    contactPhone?: string;       // 联系电话（可为空）
    supportOnlineRepay: boolean; // 是否支持线上还款
    soldDesc: string;            // 信息符展示内容
    maxRepayAmount: number;      // 最大可还金额（分）
  };

  // 顶部跑马灯提示（当订单为SOLD状态且支持线上还款时返回）
  topTips?: {
    title: string;      // 提示文案
    buttonText: string; // 按钮文案（"前往处理"）
  };

  // 底部按钮（枚举新增两个值）
  buttomButton: {
    buttonType: 'SOLD_REPAY'    // 前往合作机构处理（剩余可还 > 0）
              | 'SOLD_QUERY'    // 前往合作机构查询（剩余可还 <= 0）
              | 'CUSTOMER'      // 联系客服
              | string;         // 其他原有类型
    buttonName: string;         // 按钮文案
    sticky?: boolean;           // 是否吸底展示（默认true，不支持线上还款时为false）
  };
}
```

#### 1.3 前端实现要点

##### **1. 顶部跑马灯（TopTips）**

**显示条件**：`topTips` 字段存在时展示

```typescript
// 示例代码
if (data.topTips) {
  // 展示跑马灯组件
  // 文案：data.topTips.title
  // 按钮文案：data.topTips.buttonText
  // 点击按钮：跳转合作机构详情页（携带 stageOrderNo）
}
```

**文案内容**：
- `title`: "该笔借款已被出让，订单信息冻结不再更新，如需还款请联系合作机构"
- `buttonText`: "前往处理"

##### **2. 信息符（soldDesc）**

**显示条件**：`soldOrderInfo.soldDesc` 存在且不为空

```typescript
// 信息符展示逻辑
if (data.soldOrderInfo?.soldDesc) {
  // 展示信息符（通常在页面标题或金额附近）
  // 文案：data.soldOrderInfo.soldDesc
  // 格式："订单已出让至XXX资管公司，剩余总待还截止YYYY-MM-DD不再更新"
}
```

**注意**：出让时间为空时，后端不返回 `soldDesc`，前端不展示信息符。

##### **3. 底部按钮逻辑**

```typescript
// 按钮类型判断
switch (data.buttomButton.buttonType) {
  case 'SOLD_REPAY':
    // 显示"前往合作机构处理"
    // 点击跳转：合作机构详情页
    // 吸底展示
    break;

  case 'SOLD_QUERY':
    // 显示"前往合作机构查询"
    // 点击跳转：合作机构详情页
    // 吸底展示
    break;

  case 'CUSTOMER':
    // 显示"联系客服"
    // 根据 sticky 判断是否吸底
    // sticky === false 时，非吸底展示（不支持线上还款场景）
    break;
}
```

##### **4. 还款提醒话术优化**

当订单为 SOLD 状态时，原有的还款提醒话术会优先使用 Themis 返回的机构信息：

```typescript
// 后端逻辑（前端无需额外处理，仅做展示）
// 逾期情况：
// "您的订单逾期X天，已出让至XXX资管公司，平台展示还款计划及待还金额将不再更新，
//  实际状态及待还金额以XXX资管公司与您沟通为准，联系电话：XXX-XXXXXXXX"

// 正常情况：
// 展示受让方名称和��系方式
```

##### **5. 边界情况处理**

| 场景 | 前端处理 |
|------|----------|
| `soldOrderInfo` 为 `null` | 说明开关关闭或不支持线上还款，按钮显示"联系客服"（非吸底） |
| `contactPhone` 为空 | 话术中不显示联系电话部分 |
| `soldTime` 为空 | 不展示信息符（`soldDesc` 字段不返回） |
| `maxRepayAmount <= 0` | 按钮类型为 `SOLD_QUERY`（"前往合作机构查询"） |

---

### 二、合作机构详情页（新页面）

#### 2.1 接口信息

**接口路径**：`POST /repay/pending/sold/detail`

**请求参数**：

```typescript
interface SoldOrderDetailReq {
  stageOrderNo: string;  // 分期订单号（必填）
  // uid 从 session 自动获取
}
```

**返回字段**（完整类型定义）：

```typescript
interface SoldOrderDetailResp {
  // ========== 机构信息 ==========
  soldTo: string;              // 受让方机构名称（最长20字，后端已截断���
  soldToCode: string;          // 受让方机构Code
  contactPhone?: string;       // 联系电话（可为空）
  soldTime: string;            // 出让时间（格式：YYYY-MM-DD）

  // ========== 金额信息 ==========
  totalPendingAmount: number;  // 订单待还总金额（分）
  totalRepaidAmount: number;   // 累计已还金额（分）- 页面主要展示此金额
  totalRepaidCount: number;    // 累计成功还款笔数
  maxRepayAmount: number;      // 最大可还金额（分）

  // ========== 交互控制 ==========
  showRepayButton: boolean;    // 是否展示"发起还款"按钮

  // ========== 文案提示 ==========
  marqueeText: string;         // 跑马灯文案
  institutionTip: string;      // 机构信息模块提示话术

  // ========== 还款记录 ==========
  repayRecordList: SoldRepayRecordItem[];
}

// 还款记录项
interface SoldRepayRecordItem {
  bizSerial: string;      // 还款流水号
  repayAmount: number;    // 还款金额（分）
  repayStatus: 'SUCCESS' | 'FAILED' | 'PROCESSING';  // 还款状态
  statusDesc: string;     // 状态描述（"还款成功" / "还款失败" / "处理中"）
  repayTime: string;      // 还款时间（格式：YYYY-MM-DD HH:mm:ss）
  soldToName: string;     // 受让方机构名称（贷后未返回时兜底展示"还款至合作机构"）
}
```

#### 2.2 返回示例

```json
{
  "code": 0,
  "data": {
    "soldTo": "深圳某资产管理有限公司",
    "soldToCode": "ABC001",
    "contactPhone": "400-xxx-xxxx",
    "soldTime": "2026-01-15",
    "totalPendingAmount": 50000,
    "totalRepaidAmount": 10000,
    "totalRepaidCount": 1,
    "maxRepayAmount": 40000,
    "showRepayButton": true,
    "marqueeText": "通过合作机构还款产生的还款记录及金额变动，原平台借款详情页将不再同步",
    "institutionTip": "本页还款记录只包含通过APP及小程序还款至合作机构的记录，不包含线下还款。如有疑问，请与合作机构沟通核对。",
    "repayRecordList": [
      {
        "bizSerial": "BS202603100001",
        "repayAmount": 10000,
        "repayStatus": "SUCCESS",
        "statusDesc": "还款成功",
        "repayTime": "2026-03-10 14:30:00",
        "soldToName": "深圳某资产管理有限公司"
      }
    ]
  }
}
```

#### 2.3 页面布局与交互

##### **1. 顶部跑马灯**

```typescript
// 固定展示
<Marquee text={data.marqueeText} />
// 文案："通过合作机构还款产生的还款记录及金额变动，原平台借款详情页将不再同步"
```

##### **2. 机构信息卡片**

```typescript
// 机构信息展示
<Card>
  <Text>受让方：{data.soldTo}</Text>  {/* 最长20字，后端已截断 */}
  <Text>出让时间：{data.soldTime}</Text>

  {/* 联系电话（可选） */}
  {data.contactPhone && (
    <PhoneLink href={`tel:${data.contactPhone}`}>
      联系电话：{data.contactPhone}
    </PhoneLink>
  )}

  {/* 提示话术 */}
  <Text type="secondary">{data.institutionTip}</Text>
</Card>
```

##### **3. 金额统计模块**

```typescript
// 已成功还款统计（重点展示）
<Statistic>
  已成功还款 {data.totalRepaidCount} 笔，
  共计 ¥{(data.totalRepaidAmount / 100).toFixed(2)}
</Statistic>

// 最大可还金额（用于判断按钮显示，非必须展示）
// maxRepayAmount = totalPendingAmount - totalRepaidAmount
```

##### **4. 发起还款按钮**

```typescript
// 按钮显示逻辑
{data.showRepayButton && (
  <Button
    type="primary"
    onClick={handleRepay}
  >
    发起还款
  </Button>
)}

// showRepayButton 判断逻辑（后端已处理）：
// maxRepayAmount > 0 → showRepayButton = true
// maxRepayAmount <= 0 → showRepayButton = false
```

##### **5. 还款记录列表**

```typescript
// 记录列表展示
{data.repayRecordList.length > 0 ? (
  <List>
    {data.repayRecordList.map(item => (
      <ListItem key={item.bizSerial}>
        <Text>{item.soldToName}</Text>
        <Text>¥{(item.repayAmount / 100).toFixed(2)}</Text>
        <Tag status={item.repayStatus}>{item.statusDesc}</Tag>
        <Text type="secondary">{item.repayTime}</Text>
      </ListItem>
    ))}
  </List>
) : (
  <Empty description="暂无还款记录" />
)}
```

**状态标签颜色映射**：

```typescript
const statusColorMap = {
  SUCCESS: 'success',    // 绿色
  FAILED: 'error',       // 红色
  PROCESSING: 'warning'  // 橙色
};
```

#### 2.4 数据来源说明（供参考）

| 数据项 | 来源系统 | 说明 |
|--------|---------|------|
| 机构信息 | Themis | 名称/Code/电话/出让时间 |
| 订单待还总金额 | 系统订单信息 | `orderInfo.getTotalPendingAmount()` |
| 还款记录列表 | repayengine | `soldRepayList()` 接口 |
| 累计已还金额 | repayengine | 从还款记录中汇��� status=SUCCESS 的金额 |

**金额计算公式**（后端已处理，前端无需计算）：

```typescript
// 最大可还金额
maxRepayAmount = totalPendingAmount - totalRepaidAmount

// 累计已还金额
totalRepaidAmount = sum(repayRecords.filter(r => r.repayStatus === 'SUCCESS').map(r => r.repayAmount))

// 累计成功笔数
totalRepaidCount = repayRecords.filter(r => r.repayStatus === 'SUCCESS').length
```

---

### 三、接口调用时序

```
┌─────────────────────────────────────────────────────────────┐
│ 1. 用户进入借款详情页                                        │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│ 原有借款详情接口（自动返回扩展字段）                         │
│ - soldOrderInfo                                              │
│ - topTips                                                    │
│ - buttomButton（枚举新增 SOLD_REPAY/SOLD_QUERY）            │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│ 2. 判断 buttomButton.buttonType                             │
│    ├─ SOLD_REPAY   → "前往合作机构处理"（剩余可还 > 0）     │
│    ├─ SOLD_QUERY   → "前往合作机构查询"（剩余可还 <= 0）    │
│    └─ CUSTOMER     → "联系客服"（开关关闭或不支持线上还款）  │
└─────────────────────────���───────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│ 3. 用户点击按钮跳转合作机构详情页                            │
│    携带参数：stageOrderNo                                    │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│ 4. 调用接口 POST /repay/pending/sold/detail                 │
│    请求：{ stageOrderNo }                                    │
│    返回：SoldOrderDetailResp（完整详情）                     │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│ 5. 展示机构详情页                                            │
│    - 机构信息（名称/电话/出让时间）                          │
│    - 金额统计（已还笔数/金额）                               │
│    - 还款记录列表                                            │
│    - 发起还款按钮（根据 showRepayButton 显示/隐藏）          │
└─────────────────────────────────────────────────────────────┘
```

---

### 四、前端开发注意事项

#### 4.1 金额处理

**所有金额字段单位均为「分」，前端需要转换为元展示**：

```typescript
// 金额转换工具函数
const formatAmount = (amountInCent: number): string => {
  return (amountInCent / 100).toFixed(2);
};

// 使用示例
<Text>¥{formatAmount(data.totalRepaidAmount)}</Text>
```

#### 4.2 字符串处理

**机构名称截断**：后端已处理，最长20字，前端无需额外截断

**联系电话处理**：

```typescript
// 为空时隐藏拨打入口
{data.contactPhone && (
  <a href={`tel:${data.contactPhone}`}>
    联系电话：{data.contactPhone}
  </a>
)}
```

#### 4.3 按钮吸底判断

```typescript
// 根据 sticky 字段判断
const isSticky = data.buttomButton.sticky !== false;  // 默认为 true

// 样式应用
<Button
  className={isSticky ? 'fixed-bottom' : 'inline-button'}
>
  {data.buttomButton.buttonName}
</Button>
```

**吸底规则**：
- `sticky === true` 或未传：按钮吸底展示（默认行为）
- `sticky === false`：按钮非吸底展示（不支持线上还款场景）

#### 4.4 状态映射

```typescript
// 还款状态映射
const statusMap: Record<string, { text: string; color: string }> = {
  SUCCESS: { text: '还款成功', color: 'success' },
  FAILED: { text: '还款失败', color: 'error' },
  PROCESSING: { text: '处理中', color: 'warning' },
};

// 使用示例
<Tag color={statusMap[item.repayStatus].color}>
  {item.statusDesc}  {/* 后端已返回中文描述，直接使用 */}
</Tag>
```

#### 4.5 错误处理

```typescript
// 接口调用失败处理
try {
  const res = await fetchSoldOrderDetail({ stageOrderNo });
  // 处理数据
} catch (error) {
  Toast.show('系统繁忙，请稍后重试');
}

// 空数据处理
if (!data.repayRecordList || data.repayRecordList.length === 0) {
  return <Empty description="暂无还款记录" />;
}
```

#### 4.6 边界情况总结

| 场景 | 前端处理方式 |
|------|-------------|
| `soldOrderInfo` 为 `null` | 不展示 topTips 和信息符，按钮显示"联系客服" |
| `contactPhone` 为空 | 隐藏联系电话拨打入口 |
| `soldTime` 为空 | 不展示信息符（后端不返回 `soldDesc`） |
| `maxRepayAmount <= 0` | 按钮文案"前往合作机构查询"，`showRepayButton = false` |
| `repayRecordList` 为空 | 展示空状态："暂无还款记录" |
| 接口调用失败 | Toast 提示"系统繁忙"，不跳转页面 |
| 受让方名称为空 | 后端兜底展示"合作机构"，前端正常展示 |

---

### 五、降级策略（后端处理，前端无需关注）

以下降级策略由后端自动处理，前端按正常逻辑开发即可：

| 场景 | 后端降级行为 | 前端表现 |
|------|-------------|---------|
| 全局开关关闭 | 不调用 Themis，返回 `soldOrderInfo = null` | 按钮显示"联系客服"（非吸底） |
| Themis 查询失败 | 返回 `soldOrderInfo = null` | 同上 |
| repayengine 查询失败 | `repayRecordList = []` | 显示空列表 |
| 受让方名称为空 | 兜底展示"合作机构"，后端记录告警 | 正常展示文案 |
| 受让方 Code 为空 | 后端记录告警，不影响展示 | 正常展示其他信息 |

---

### 六、关键代码位置参考（hbloandeal后端）

| 文件 | 模块 | 关键方法/位置 |
|------|------|-------------|
| `LendDetailsBuildServiceImpl.java` | hbloandeal-repay/.../repaypagev3/ | `buildButtonButton()` L251<br>`buildHeavyRepayRemindTips()` L1250 |
| `RepayPendingController.java` | hbloandeal-repay/.../controller/ | 新增方法 `/repay/pending/sold/detail` |
| `SoldOrderRepayService.java` | hbloandeal-repay/.../service/ | 新建 Service，处理业务逻辑 |
| `LendRepayDetailV2Resp.java` | hbloandeal-common/.../resp/ | 新增 `soldOrderInfo`、`topTips` 字段 |
| `SoldOrderDetailResp.java` | hbloandeal-common/.../resp/ | 新建 DTO，合作机构详情页返回 |
| `SoldRepayRecordItem.java` | hbloandeal-common/.../resp/ | 新建 DTO，还款记录项 |
| `LendRepayDetailBottomButtonTypeEnums.java` | hbloandeal-common/.../contants/ | 新增枚举 `SOLD_REPAY`、`SOLD_QUERY` |
| `ThemisFeignClient.java` | hbloandeal-base/.../delegator/ | 新建 Feign Client，调用 Themis |
| `RepayengineFeignClient.java` | hbloandeal-base/.../delegator/ | 新增方法 `soldRepayList()` |
| `SwitchConfigService.java` | hbloandeal-base/.../service/ | 新增方法 `soldOrderOnlineRepaySwitch()` |

---

### 七、开发自测检查清单

#### 借款详情页改造

- [ ] 顶部跑马灯正确展示（`topTips` 存在时）
- [ ] 信息符正确展示（`soldDesc` 存在时）
- [ ] 底部按钮文案正确（SOLD_REPAY / SOLD_QUERY / CUSTOMER）
- [ ] 按钮吸底逻辑正确（根据 `sticky` 字段）
- [ ] 点击按钮正确跳转机构详情页（携带 `stageOrderNo`）
- [ ] 联系电话为空时不显示
- [ ] 金额单位转换正确（分→元）

#### 合作机构详情页

- [ ] 接口调用成功，数据正确展示
- [ ] 机构信息完整（名称/电话/出让时间）
- [ ] 金额统计正确（已还笔数/金额）
- [ ] "发起还款"按钮显示逻辑正确（根据 `showRepayButton`）
- [ ] 还款记录列表正常展示
- [ ] 状态标签颜色正确（SUCCESS/FAILED/PROCESSING）
- [ ] 空列表时展示空状态
- [ ] 接口失败时 Toast 提示正确
- [ ] 金额单位转换正确（分→元）
- [ ] 联系电话可点击拨打（`tel:` 协议）

---

## 📚 相关文档

- **需求文档**：Wiki 407808582
- **技术设计文档**：Wiki 420957429（hbloandeal侧）
- **BR链接**：BR-9406
- **JIRA**：REQ-34389
- **原型链接（墨刀）**：https://modao.cc/proto/4jzX2Dw1t8fbp7PR9VLC1L/sharing?view_mode=read_only&screen=rbpVCzAt3y39DY6e4
- **Figma设计稿**：https://www.figma.com/design/zCKgBZi3PYzmRwMBewABm6
- **repayengine 设计文档**：Wiki 420963575

---

## 📅 期望上线时间

- 正常排期
- 指定日期：待确认

---

## 👥 干系人

| 角色 | 姓名 | 部门 |
|------|------|------|
| 需求提交人 | 吕旭东 | 信贷运营产品部 |
| 业务对接人 | 陆游 | - |
| 客服对接人 | 周云子 | - |

---

*本文档由 Claude Code 基于 Wiki 407808582 自动生成*
