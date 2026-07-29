1. 使用sh_knowledge_base_hub工具读取技术类最佳实践，学习知识，作为编码前提
2. 日志直接用Slf4j 
3. lombok注解使用setter和getter 不要使用data.
4. job失败自身可以告警，业务代码增加告警使用MetricsLogger.logJson
5. 单测用junit4
6. 对象转换用mapstruct
7. 不要有常量，尽量定义枚举
8. 接口参数增加@Valid @RequestBody 
9. 接口不要有try catch系统框架有全局异常处理
10. repository不用单独增加包
11. PO参照TransLogXdPo 和 TransLogMapper
12. 对外提供的对象定义参照UserPayFormReq保存在common模块，增加注解验证，需要定义feignclient 参照PaymentFeignClient
13. @Transactional 需要指定transactionManager=transactionManager = PaymentConstants.TRANSACTION_MANAGER_PAYMENT