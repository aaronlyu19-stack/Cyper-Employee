package cn.caijiajia.channelcoreapi.api.handler.bean.repay;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 还款结果响应
 *
 * @author: wuqingwu
 * @create: 2025/02/12 11:20
 */
@Getter
@Setter
@Accessors(chain = true)
public class RepayQueryResp extends BaseResp {
    private static final long serialVersionUID = -8985509780985070973L;

    /**
     * 还款流水号，用于唯一标识一笔还款记录。
     */
    private String channelRepaySerial;

    /**
     * 还款流水号，用于唯一标识一笔还款记录。
     */
    private String repaySerial;
    /**
     * 还款状态，取值如下：
     * <ul>
     *     <li>SUCCESS：还款成功</li>
     *     <li>FAILED：还款失败</li>
     *     <li>PROCESSING：还款处理中</li>
     *     <li>PART_SUCCESS：还款部分成功</li>
     * </ul>
     */
    private String repayStatus;
    /**
     * 还款描述
     */
    private String repayDesc;
    /**
     * 还款提交总金额，单位为分。
     */
    private Integer repayAmount;
    /**
     * 还款成功金额，单位为分。记录该笔还款中成功还款的具体金额。
     */
    private Integer repaySuccessAmount;
    /**
     * 还款失败金额，单位为分。记录该笔还款中失败还款的具体金额。
     */
    private Integer repayFailedAmount;
    /**
     * 是否部分扣款
     * <ul>
     *     <li>Y：是</li>
     *     <li>N：否</li>
     * </ul>
     */
    private String partDeduct;
    /**
     * 返现金额，单位为分。在还款过程中获得的返现金额。
     */
    private Integer rebackAmount;
    /**
     * 减免金额，单位为分。在还款过程中获得的减免金额。
     */
    private Integer reduceAmount;
    /**
     * 还款成功明细列表，包含了每一笔还款成功的详细信息。
     */
    private List<RepayDetail> repayDetailList;
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 更新时间戳
     */
    private Long updateStamp;


    /**
     * 银行卡号，用于还款的银行卡号码。
     */
    private String bankCardNo;


    @Getter
    @Setter
    @ToString
    public static class RepayDetail{

        /**
         * 渠道订单号，用于唯一标识一笔贷款订单。
         */
        private String channelLoanId;
        /**
         * 期数，表明当前还款对应的是第几期。
         */
        private Integer stageNo;
        /**
         * 本次还款成功金额，单位为分。
         */
        private Integer repayAmount;
        /**
         * 本次成功还款本金，单位为分。
         */
        private Integer repayPrincipal;
        /**
         * 本次成功还款利息，单位为分。
         */
        private Integer repayInterest;
        /**
         * 本次成功还款保费，单位为分。
         */
        private Integer repayGuaranteeFee;
        /**
         * 本次成功还款罚息，单位为分。
         */
        private Integer repayPen;
        /**
         * 本次成功还款滞纳金，单位为分。
         */
        private Integer repayLateFee;
        /**
         * 本次成功还款提前结清手续费，单位为分。
         */
        private Integer repayPrepaymentFee;

        /**
         * 还款时间
         */
        private Long repayDate;

        /**
         * 调整本金
         */
        private Integer changePrinciple;

        /**
         * 调整利息
         */
        private Integer changeInterest;

        /**
         * 调整罚息
         */
        private Integer changePen;

        /**
         * 调整保费
         */
        private Integer changeGuaranteeFee;

        /**
         * 调整提前结清手续费
         */
        private Integer changeEarlySettleFee;
    }
}
