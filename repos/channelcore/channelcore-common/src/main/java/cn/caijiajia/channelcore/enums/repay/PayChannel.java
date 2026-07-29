package cn.caijiajia.channelcore.enums.repay;

import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * <pre>
 * 支付渠道
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/22
 */
@Getter
@AllArgsConstructor
public enum PayChannel {

    DOCKING("资方支付"),
    PAYMENT("数禾支付"),
    GUARANTEE("担保渠道支付"),
    PARTNER("合作方渠道"),
    TOUTIAO("今日头条扣款"),
    SYSTEM("系统调整"),
    COUPON("优惠券抵扣"),
    AO_OFFLINE("数禾线下支付"),
    DOCKING_OFFLINE("资方线下支付"),
    ACCOUNT_BALANCE("溢缴款账户支付");

    private final String caption;
}
