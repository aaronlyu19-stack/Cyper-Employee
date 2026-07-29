package cn.caijiajia.channelcore.enums.repay;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 支付方式
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/22
 */
@Getter
@AllArgsConstructor
public enum PayType {

    /**
     * 外部渠道扣款,适用于不通过 Payment 或 Docking 渠道扣款的情况，如今日头条API渠道
     */
    TOUTIAO_PAY("头条渠道扣款"),
    /**
     * 系统调账使用，外部调用请勿使用该类型
     */
    SYSTEM_PAY("系统调整兼容"),
    /**
     * 适用于微信支付的情况，微信支付是已扣款后入账
     */
    WECHAT_PAY("微信支付"),
    /**
     * 适用于通过借记卡支付的情况
     */
    DEBIT_CARD("银行卡支付"),
    /**
     * 适用于通过数禾自有账户体系的扣款
     */
    OVER_PAY("溢缴款支付"),
    /**
     * 适用于通过数禾自有账户体系的扣款
     * @deprecated 使用 OVER_PAY 替代
     */
    @Deprecated
    BALANCE_PAY("溢缴款支付"),
    /**
     * 数禾线下还款
     */
    AO_OFFLINE_PAY("AO线下还款"),
    /**
     * 资方线下还款
     */
    BGW_OFFLINE_PAY("资方线下还款"),
    /**
     * 适用于抵用券支付的情况
     */
    COUPON_PAY("抵用券支付"),
    /**
     * 适用于折扣券支付的情况
     */
    DEDUCT_PAY("折扣券支付"),
    /**
     * 适用于中原批扣、线下还款数据回灌
     */
    ZHONGYUAN_PAY("中原支付"),
    /**
     * 适用于美团api还款数据回灌
     */
    MEITUAN_PAY("美团支付"),
    /**
     * 适用于海尔批扣、线下还款数据回灌
     */
    HAIER_PAY("海尔支付"),
    /**
     * 适用于支付宝app支付的情况
     */
    ALIPAY_SDK("支付宝支付"),
    /**
     * 适用于支付宝API（后台支付）支付的情况
     */
    ALIPAY_API("支付宝支付"),

    /**
     * 适用于众安批扣、线下还款数据回灌
     */
    ZA_PAY("众安支付"),

    /**
     * 资方线下支付，SNBANK新增
     */
    FUND_OFFLINE_PAY("资方线下支付"),
    /**
     * 兴业消金回灌支付
     */
    XYXJ_PAY("兴业消金回灌支付"),
    /**
     * XWBANK回灌支付
     */
    XWBANK_PAY("新网银行回灌支付"),
    /**
     * FMFR回灌支付
     */
    FMFR_PAY("富民银行回灌支付")
    ;

    private final String caption;
}
