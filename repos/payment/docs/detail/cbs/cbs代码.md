# 代码约束
1. 依据cbs需求.md 完成代码。
2. 使用工具mcp sh_knowledge_base_hub阅读技术类最佳实践知识库
2. 代码约束参照code_rules.md
3. 参照MarketingBalancePollingJob代码写。
4. cbs相关的功能增加一个子包,repo不用增加
5. 测试驱动，核心service增加单元测试

# 检查结果1
1. 到底用哪个渠道同步最新的，使用job 的externalData，转换成对象，渠道和分页大小
2. CbsSyncJob 抽取到service，去除冗余的email和prop配置
3. PAY_LOG去除。
4. 根据job参数查询DataChannel。
5. 修改CbsController接口对象定义，并增加feignclient。
6. CbsQueryRequest和CbsQueryResponse定义放在common包，feign和controller公用
7. CbsQueryResponse的code 改成 result，boolean类型，调用成功是true，否则是false，默认值false，CbsQueryRequest的接口增加默认值，全部不可空
8. CbsQueryService直接使用CbsQueryRequest，默认值逻辑去除，使用mapstruct调整BeanUtils.copyProperties(info, vo)
9. queryData的接口抽象成对象，方便增加参数，channelMap改成Autowire，增加BizTypeEnumV2.CBS_SYNC枚举，BankDataChannel改成CbsBankDataChannel，渠道名称改成ThirdPartyChannel.CBSPAY
10. CbsSyncResponse的code改成result boolean类型是否成功
11. CbsSyncDataItem的modifyType status增加枚举，修改领域对象为枚举类型
12. 去除DataChannel和ChannelFactory 直接使用CbsBankDataChannel 参数CbsChannelQueryRequest 增加channel
