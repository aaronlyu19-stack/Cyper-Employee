package cn.caijiajia.accountingoperation.common.msg;

import lombok.*;

/**
 * @program: accountingoperation-parent
 * @description: 人工扣款消息-新
 * @author: moruihai
 * @create: 2021-08-09 14:57
 **/

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ManualDeductResultNewMsg {

    /**
     * 还款状态（还款成功、部分还款成功、还款失败）
     * SUCCESS:还款成功，PART_SUCCESS:部分还款成功，FAILURE:还款失败
     */
    private String repayStatus;

    /**
     * 对客失败原因,经过字典装换后的。
     */
    private String failCauseForCustomer;

    /**
     * 还款成功金额
     */
    private Integer repaySuccessAmount;

    /**
     * 还款失败金额
     */
    private Integer repayFailureAmount;

    /**
     * 本次还款减免金额
     */
    private Integer reduceAmount;

    /**
     * 本次还款返现金额
     */
    private Integer rebackAmount;

    /**
     * 本次还款返现渠道（溢缴款、银行卡）
     * <p>
     * DEBIT:还享花溢缴款帐户，DEBIT_CARD:储蓄卡尾号XXXX
     */
    private String rebackChannel;

    /**
     * 还款方式，微信、溢缴款、[扣款银行][卡后四位]、对公工单号后四位
     * <p>
     * WECHAT_PAY：微信，
     * BALANCE_PAY:溢缴款，
     * 储蓄卡[卡后四位]：ex：储蓄卡0627
     * <p>
     * 对公还款[对公单号后四位]：ex：对公还款4532
     * 如果是溢缴款+银行卡支付，则取银行卡支付。
     */
    private String repayWay;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 订单产品类型，格式："productCd1,productCd2,productCd3"
     */
    private String productCds;

    /**
     * 场景码
     */
    private String sceneCode;

    /**
     * 用户uid
     */
    private String uid;
    /**
     * 借款渠道，用于区分小店邦和还呗
     *
     * HB_DS（小店邦）、HB、...
     *
     * 如果同时存在多个channel，以列表的形式带出，用英文逗号分隔
     */
    private String channel;
}

