package cn.caijiajia.hbloandeal.common.msg;

import lombok.*;

/**
 * 功能描述：
 * 带场景码的还款消息处理
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/6/18 11:39 上午
 */

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayResultWithSceneMsg {
    private String uid;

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
     * 还款成功金额,单位分
     */
    private Integer repaySuccessAmount;

    /**
     * 还款失败金额,单位分
     */
    private Integer repayFailureAmount;

    /**
     * 还款减免金额,单位分
     */
    private Integer reduceAmount;

    /**
     * 本次还款返现金额
     */
    private Integer rebackAmount;
    /**
     * 本次还款返现渠道
     * DEBIT_CARD 银行卡
     * DEBIT  溢缴款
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
     * 场景码
     */
    private String sceneCode;

    /**
     * channel:获取channel
     */
    private String channel;

    /**
     * productCds
     */
    private String productCds;

    /**
     * 操作类型 （还款订单切换支付方式主动关单等）
     */
    private String operationType;

}
