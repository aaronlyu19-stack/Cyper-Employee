# DCP 开户流程模块

## 概览

- **路径**：`src/pages/dcp/`
- **技术栈**：React 17 + DVA + Less + CSS Modules
- **路由前缀**：`/dcp-*`
- **状态**：维护中

## 业务逻辑

DCP（Digital Credit Product）开户流程模块，负责用户从引导到完成开户的完整链路。

### 核心页面流程

```mermaid
flowchart LR
    A["首页\n/dcp-home"] --> B["详情\n/dcp-detail"]
    B --> C["安全验证\n/dcp-safety"]
    C --> D["引导页\n/dcp-lead"]
    D --> E["身份认证\n/dcp-identification"]
    E --> F["人脸识别\n/dcp-face"]
    F --> G["激活确认\n/dcp-card"]
    G --> H["银行卡选择\n/dcp-banklist"]
    H --> I{"开户结果"}
    I -->|"成功"| J["开户成功\n/dcp-openSuccess"]
    I -->|"失败"| K["开户失败\n/dcp-openError"]
    I -->|"等待"| L["等待开户\n/dcp-waitOpenAccount"]
    G --> M["绑定失败\n/dcp-bindFail"]
    A --> N["找回信息\n/dcp-retrieveInfo"]
    A --> O["更新信息\n/dcp-updateAccount"]
    A --> P["转账\n/dcp-transfer"]
    A --> Q["降级页\n/dcp-fallback"]
```

### 关键功能

1. **开户引导**：引导用户完成开户准备
2. **身份认证**：OCR + 人脸识别双重验证
3. **银行卡绑定**：支持多家银行卡绑定激活
4. **信息管理**：支持信息找回和更新
5. **降级处理**：异常场景的降级展示

### 人脸识别

- 支��多供应商：原力（YUAN_LI）等
- 通过 `@shuhejs/shuheapi` 调用原生人脸识别能力

## 系统设计

### 目录结构

```
dcp/
├── dcphome/              # 首页
├── dcphome-detail/       # 详情页
├── dcphomeV2/            # 首页 V2（迭代版本）
├── safety/               # 安全验证
├── lead/                 # 引导页
├── identification/       # 身份认证
├── face/                 # 人脸识别
├── card/                 # 激活信息确认
├── bankList/             # 银行卡列表
├── open-success/         # 开户成功
├── open-error/           # 开户失败
├── wait-openAccount/     # 等待开户
├── retrieve-info/        # 找回信息
├── bind-fail/            # 绑定失败
├── UpdateInfo/           # 更新信息
├── transfer/             # 转账
├── fallback/             # 降级页
├── components/           # 模块共享组件
├── constant/             # 常量定义
├── images/               # 静态图片
├── lib/                  # 模块内部库
└── services.js           # API 服务
```

### 状态管理

使用 DVA model，通过 `connect` 连接组件与 store。旧代码模式，维护时保持一致。

## Gaps

- 各子页面的详细交互流程需要产品/设计同学补充
- dcphomeV2 与 dcphome 的灰度切换策略需要确认
