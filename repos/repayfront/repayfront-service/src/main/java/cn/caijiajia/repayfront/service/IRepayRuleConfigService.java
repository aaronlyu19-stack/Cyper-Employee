package cn.caijiajia.repayfront.service;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.DarkPeriodModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.repay.RepayCheckModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.repay.RepayControlModule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.configuration.dto.PayToolFundConfig;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;

import java.util.Optional;

/**
 * <pre>
 * 还款校验规则相关服务
 * 查询
 * 映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/4/13
 */
public interface IRepayRuleConfigService {

    /**
     * 根据还款场景对应的校验规则，从资金配置中心或账务车间获取配置。
     * 资金配置的获取依据不同场景有所区别：
     * - 从资金配置中心获取配置时：仅需资金包信息。
     * - 从账务车间获取配置时：需要资金包、产品、渠道组等信息。
     *
     * @param assetBank       资金方标识
     * @param assetId         资金包标识
     * @param repayWay        还款方式
     * @param productCd       产品标识
     * @param channelGroup    渠道组标识
     * @param assetsAttribute 资金属性
     * @param uid             用户id
     * @return 返回资金配置中心的还款校验规则对象，如果无法获取则返回null。
     * @see cn.caijiajia.repayengine.common.enums.RepayWay 还款方式枚举
     */
    RepayRuleBo getRepayRuleByAssetKeyAndRepayWay(String assetBank, String assetId, RepayWay repayWay, String productCd, String channelGroup, String assetsAttribute, String uid);

    /**
     * 获取还款控制模块
     * 使用场景:
     * 1. 账单制还款校验: 当期plan-单期提前提交，时间限制规则(EarlyRepayLimitDays)
     * 2. 账单制还款校验: 当期plan-单期提前提交规则(EarlyRepay)
     * 3. 还款规则配置信息: 当期到期plan-单期提交(EarlyRepay)
     * 4. 还款规则配置信息: 当期plan-单期提前提交，时间限制(EarlyRepayLimitDays)
     * 5. 还款规则配置信息: 当期到期plan-单期提交(ExpireRepay)
     * 6. 还款规则配置信息: 逾期前部分还款(AppBeforePartRepayExceed)
     * 7. 还款规则配置信息: 最后一期的提前结清(ClearEarlyOnlyLastPlan)
     * 8. 还款规则配置信息: 该订单放款日x日内不得还款；对应对客message(RepayLimitMsg)
     *
     * @param assetBank 银行
     * @param assetId   资金包
     * @param uid       用户id
     * @return 还款控制模块
     */
    RepayControlModule getRepayControlModule(String assetBank, String assetId, String uid);

    /**
     * 获取还款校验模块
     * 使用场景:
     * 1. 还款规则配置信息: 对资结清前是否支持兜底扣(FundSettlePocketDeduction)
     * 2. 支付工具校验策略入参: 对资结清前是否支持兜底扣(FundSettlePocketDeduction)
     * 3. 还款校验规则策略入参: 对资结清前是否支持兜底扣(FundSettlePocketDeduction)
     *
     * @param assetBank 银行
     * @param assetId   资金包
     * @param uid       用户id
     * @return 还款校验模块
     */
    RepayCheckModule getRepayCheckModule(String assetBank, String assetId, String uid);

    /**
     * 获取还款前置校验模块
     * 使用场景:
     * 1. 校验灵活还款业务的特殊配置: 还款校验-灵活还款剩余本金最小金额(flexibleRepayRemainPrincipalMinAmount)
     * 2. 校验灵活还款业务的特殊配置: 还款校验-灵活还款还款最小金额(flexibleRepayMinAmount)
     *
     * @param bank    银行
     * @param assetId 资金包
     * @param uid     用户id
     * @return 还款前置校验模块
     */
    RepayRule.RepayFront repayFront(String bank, String assetId, String uid);

    /**
     * 微信支付配置
     * 使用场景:
     * 1. 支付工具校验: 是否支持微信支付配置(wechatPay)
     * 2. 支付工具校验策略入参: 是否支持微信支付配置(wechatPay)
     *
     * @param bank       银行
     * @param assetId    资金包
     * @param fundSettle 资方是否结清
     * @param uid        用户id
     * @return 微信支付配置
     */
    Optional<PayToolFundConfig> weChatPay(String bank, String assetId, boolean fundSettle, String uid);

    /**
     * 支付宝支付配置
     * 使用场景:
     * 1. 支付工具校验: 是否支持支付宝支付配置(aliPay)
     * 2. 支付工具校验策略入参: 是否支持支付宝支付配置(aliPay)
     *
     * @param bank       银行
     * @param assetId    资金包
     * @param fundSettle 资方是否结清
     * @param uid        用户id
     * @return 支付宝支付配置
     */
    Optional<PayToolFundConfig> aliPaySdk(String bank, String assetId, boolean fundSettle, String uid);

    /**
     * 支付宝支付配置
     * 使用场景:
     * 1. 支付工具校验: 是否支持支付宝支付配置(aliPay)
     * 2. 支付工具校验策略入参: 是否支持支付宝支付配置(aliPay)
     *
     * @param bank       银行
     * @param assetId    资金包
     * @param fundSettle 资方是否结清
     * @param uid        用户id
     * @return
     */
    Optional<PayToolFundConfig> aliPayApi(String bank, String assetId, boolean fundSettle, String uid);

    /**
     * 还款黑暗期校验
     * 如果在黑暗期,返回报错信息
     *
     * @param bank    银行
     * @param assetId 资金包
     * @param uid     用户id
     * @return 还款黑暗期是否支持
     */
    String repayDarkPeriodBlock(String bank, String assetId, String uid);

    /**
     * 获取还款黑暗期配置
     * 使用场景:
     * 1. 还款规则配置信息: 对客黑暗期(darkPeriod)
     * 2. 还款规则配置信息: 对客黑暗期开始时间(darkStartTime)
     * 3. 还款规则配置信息: 对客黑暗期结束时间(darkEndTime)
     *
     * @param assetBank 银行
     * @param assetId   资金包
     * @param uid       用户id
     * @return 还款黑暗期配置
     */
    DarkPeriodModule getDarkPeriodModule(String assetBank, String assetId, String uid);
}
