# 客户中心运营管理

客户中心运营管理系统，详细设计：[客户中心运营管理](http://wiki.caijj.net/pages/viewpage.action?pageId=294637824)

对应OPR服务：[custaccountopr](http://gitlab.caijj.net/yanfayibu/server-trade/custaccountopr)

SIT环境链接：[客户中心运营系统](http://moka.dmz.sit.caijj.net/customercenterui/#/customer-templates)

PORD环境链接：[客户中心运营系统](http://moka.dmz.prod.caijj.net/customercenterui/#/customer-templates)


### 功能清单

- [x] 客户信息模板；

- [x] 客户注销校验以及注销执行

- [x] 客户姓名黑名单校验

- [x] 客户信息模板审批接入

- [x] 支持多主体（通过opr转发到不同的主体客户中心运营管理服务）

- [ ] 视图

   - [x] 客户九要素视图
  
   - [ ] 客户信贷视图
  
   - [ ] 客户权益视图
  
   - [ ] 客户触达视图
  
   - [ ] 客户协议视图
  
   - [ ] 客户资产视图
  
   - [ ] 客户风险视图
  
   - [ ] 客户企业视图

- [ ] 数据权限申请


### 代码结构
```text
└─cn.caijiajia.customercenter.operation       
    │
    ├─configuration   配置类
    │  └─CustomerCenterOperationConfiguration.java   运营系统配置类，多为confplus
    ├─controller
    │  │  CustomerOperationController.java          【运营系统】客户注销管理类接口   
    │  │  CustomerTemplateController.java           【运营系统】客户信息模板接口
    │  │  OperationOpenApiController.java           【运营系统】客户OPENAPI接口
    │  │  ViewDetailController.java                 【运营系统】客户信息视图接口
    │  └─ SystemSupportController.java              【运营系统】O端支撑性功能接口,如：全局枚举
    │  
    ├─service
    │  │  ApprovalLogService.java                    审批日志服务
    │  │  ApprovalService.java                       审批服务：会比对数据，加工审批参数，提交审批
    │  │  CustomerTemplateService.java               客户信息模板服务
    │  │  CustomerTemplateLogService.java            客户信息模板变更日志服务
    │  │  InvalidBlackNameService.java               客户姓名黑名单服务
    │  │  SystemConfigService.java                   系统操作枚举约束服务  
    │  │  CustomerOperationService.java              客户注销入口服务
    │  │  CustomerViewService.java                   客户视图服务
    │  │  MainInfoChangeLogService.java              客户变更日志服务
    │  └─ maskRule                                   脱敏规则服务      
    │  │  │  AddressRule.java                        地址检脱敏规则
    │  │  │  IdCardRule.java                         身份证脱敏规则
    │  │  │  NameRule.java                           姓名脱敏规则
    │  │  └─ PhoneRule.java                          手机号脱敏规则
    │  └─closeCheck                                  客户注销服务       
    │     │  AssetLatteCheckService.java             拿铁资产注销校验
    │     │  VipCheckService.java                    会员服务注销校验
    │     │  CollectionLawSuitSCheckService.java     订单法诉注销校验
    │     │  CollectionSoldCheckService.java         订单转让注销校验
    │     │  OrderCheckService.java                  待还订单注销校验
    │     │  OverPaymentCheckService.java            溢缴款注销校验
    │     │  PreLoanCheckService.java                溢缴款注销校验
    │     └─ RefundCheckService.java                 退款和返现注销校验
    └─consumer
       └─  ApprovalMessageConsumer.java              审批消息处理

```





