package cn.caijiajia.hbloandeal.repay.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author hh～～
 * @Description：还款页面中文字展示相关配置
 * @date 2024-03-21 10:46
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageInfoTextConfBo {

    /**
     * 本金
     */
    private String principalStr;

    /**
     * 利息
     */
    private String feeStr;

    /**
     * 担保费
     */
    private String warrantyFeeStr;

    /**
     * 提前结清手续费
     */
    private String prepaymentFeeStr;

    /**
     * 息费
     */
    private String totalFeeStr;

    /**
     * 优惠
     */
    private String couponWarrantyFeeStr;

    /**
     * 已还
     */
    private String hadRepayStr;

    /**
     * 还款处理中
     */
    private String repayStatusDescPayingProcess;

    /**
     * 还款成功
     */
    private String repayStatusDescPaySuccess;

    /**
     * 部分还款成功
     */
    private String repayStatusDescPartPaySuccess;

    /**
     * 还款失败
     */
    private String repayStatusDescPayFailed;

    /**
     * 还款
     */
    private String repayMethodTitleDefault;

    /**
     * 自动扣款
     */
    private String repayMethodTitleAutoDeduct;

    /**
     * 主动还款
     */
    private String repayMethodTitleManualRepay;

    /**
     * 线下还款
     */
    private String repayMethodTitleAoOffline;

    /**
     * 还款金额
     */
    private String repayAmtItemName;

    /**
     * 还款方式
     */
    private String repayWayItemName;

    /**
     * 支付方式
     */
    private String payTypeItemName;

    /**
     * 还款时间
     */
    private String repayTimeItemName;

    /**
     * 借款卡
     */
    private String cardTypeDescDefault;

    /**
     * 借款储蓄卡
     */
    private String cardTypeDescDebit;

    /**
     * 借款信用卡
     */
    private String cardTypeDescCredit;

}
