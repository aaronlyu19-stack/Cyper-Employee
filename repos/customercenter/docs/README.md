# customercenter 系统文档

| 功能 | 逻辑文档 | 接口文档 | 说明 |
|------|---------|---------|------|
| 用户绑定新卡 | current/绑定新卡.md | current/绑定新卡接口.md | POST /card 初始化绑定银行卡 |
| 用户卡查询 | current/用户卡查询.md | current/用户卡查询接口.md | 按cardIds/cardNo/uid三种维度查询卡片信息 |
| 卡bin | current/卡bin.md | current/卡bin接口.md | 卡BIN查询（最长前缀匹配）、分页查询 |
| 银行卡 | current/银行卡.md | current/银行卡接口.md | 银行卡绑定/解绑/更新/查询/默认卡/合同同步等15个接口 |
| 联系人 | current/联系人.md | current/联系人接口.md | 号码服务（ShardingSphere分库分表）、联系人管理、地址查询等7个FeignClient接口 |
| 输入项 | current/输入项.md | 无 | 风控决策输入项查询（反欺诈用户计数、旧Card系统兼容）4个内部接口 |
| 客户信息 | current/客户信息.md | current/客户信息接口.md | 客户创建(两阶段)/实名/信息更新/证件更新/状态管理/注销/查询等20个FeignClient接口+14个SDK代理方法 |
| 客户信息管理 | current/客户信息管理.md | current/客户信息管理接口.md | 客户预创建/创建/实名/查询/更新/变更日志（CustomerController 9个方法） |
| 银行卡管理 | current/银行卡管理.md | current/银行卡管理接口.md | 默认卡/卡查询/CardBin/渠道绑定/合同同步/手机号更新（CardController+CardBinController 10个方法） |
| 客户联系信息 | current/客户联系信息.md | current/客户联系信息接口.md | 联系人查询/LBS地址/联系人新增（CustomerContactController 3个方法） |
| 客户数据处理 | current/客户数据处理.md | current/客户数据处理接口.md | 年龄计算/客户查询/证件有效期/用户状态/LBS校验/邮箱校验（CustomerOpenApiController 7个方法） |
| 客户地址解析 | current/客户地址解析.md | current/客户地址解析接口.md | 地址信息查询/在线解析/批量查询/身份证城市（CustomerParseAddressController 4个方法） |
| 号码服务 | current/号码服务.md | current/号码服务接口.md | 通讯录采集查询/保存（ContactCollectionController 2个方法，ShardingSphere分库分表） |
| 银行卡输入项 | current/银行卡输入项.md | current/银行卡输入项接口.md | 卡号查卡/uid查卡/活跃用户数/注销用户数（InputItemController 4个方法） |
| 省市区编码 | current/省市区编码.md | current/省市区编码接口.md | 身份证/地址省市区编码查询（DistrictCodeController 2个方法，Redis+DB双层缓存） |
| 运营支撑 | current/运营支撑.md | current/运营支撑接口.md | 姓名敏感词校验/系统枚举查询（SystemSupportController 2个方法） |
| 客户注销管理 | current/客户注销管理.md | current/客户注销管理接口.md | 注销校验/执行注销（CustomerOperationController 2个方法，8系统并发校验） |
| 补件信息处理 | current/补件信息处理.md | current/补件信息处理接口.md | 补件查询/提交/V2查询（SupplementController 3个方法） |
| 客户资产信息 | current/客户资产信息.md | current/客户资产信息接口.md | 资产信息查询（CustomerPropertyController 1个方法，策略模式5种资产类型） |
| 运营视图 | current/运营视图.md | current/运营视图接口.md | 客户信息视图/脱敏查询（ViewDetailController 2个方法） |
| 客户信息模板 | current/客户信息模板.md | current/客户信息模板接口.md | 模板列表/变更记录查询（CustomerTemplateController 2个方法，多租户隔离） |
| 客户Hash | current/客户Hash.md | current/客户Hash接口.md | MD5/SHA256哈希反查客户（CustomerHashController 1个方法，9种哈希类型） |
| 公共组件 | current/公共组件.md | 无 | 框架级通知接收/业务流程分片恢复Job（外部依赖，非本库代码） |