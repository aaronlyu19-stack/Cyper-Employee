package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants;

import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.ILendBizCacheEnum;
import lombok.Getter;

/**
 * @author liMingLiang
 */
public enum LendBizCacheEnum implements ILendBizCacheEnum {

    /**
     * 业务流水号，用于关联某一个业务场景的缓存集合
     */
    BIZ_SERIAL("业务流水号"),

    USER_INFO_FROM_USER("用户信息『user』"),

    USER_INFO_FROM_PERSONAS("用户信息『personas』"),

    CUSTOMER_INFO_FROM_PERSONAS("客户信息『personas』"),

    USER_AUDIT_STATUS("用户审核状态"),

    LIMIT_ACCOUNT("额度账户"),

    ACCOUNT_INTEGRATION("账户整合"),

    COUPON("优惠券"),

    PRODUCT_SUB_CD("子产品信息"),

    LEND_CARD("借款卡"),

    REPAY_CARD("还款卡"),

    TNQ_BILL("借款订单"),

    LEND_AUDIT_RESULT("借款审核结果"),

    LEND_AUDIT_INNER_RESULT("借款审核结果内审"),

    LEND_AUDIT_THIRD_PARTY_RESULT("借款审核结果外审"),

    DOCKING_NOTIFY_RESULT("资方放款结果"),

    BX_CALLBACK_RESULT("百信回调结果"),

    LOAN_STAGE_ORDER_ADAPT_INFO("老核心借款订单相关信息适配服务"),

    LEND_RULE_FROM_FUND_CONFIG("资金配置中心「LendRule」"),

    REPAY_CARD_NO_SUPPORTS_CHANNEL("还款引擎还款卡支持渠道"),

    ACCOUNTING_PROCESS_FROM_FUND_CONFIG("资金配置中心「AccountingProcess」"),
    FUNDS_PARTNER_FROM_FUND_CONFIG("资金配置中心「AccountingProcess」"),
    CREDIT_BASIC_CONFIG("资金配置中心「CreditBasicConfigModule」"),
    LEND_AUDIT_EXTEND_INFO("贷中审核拓展信息"),
    ;


    @Getter
    private final String caption;

    LendBizCacheEnum(String caption) {
        this.caption = caption;
    }

    @Override
    public LendBizCacheEnum cacheEnum() {
        return this;
    }
}
