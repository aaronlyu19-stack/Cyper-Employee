package cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ZhxRepayResultResponse extends DefaultResponseBody {
    private String userId;
    private String channel;
    private String thirdOrderNo;
    private String orderNo;
    private String repaymentId;
    private String innerSerial;
    private String periodNos;
    private Integer amount;
    private Integer principal;
    private Integer fee;
    private Integer warrantyFee;
    private Integer interest;
    private Integer lateFee;
    private Integer prepaymentFee;
    private long resultTime;
    private long createTime;
    private String remark;
    private String status;
    private Integer successAmount;
    private RepayApplyResultResp repayApplyResultResp;
    private Integer failAmount;

    /**
     * 本次成功还款本金
     */
    private Integer successPrincipal;
    /**
     * 本次成功还款利息
     */
    private Integer successFee;
    /**
     * 本次成功还款保费
     */
    private Integer successWarrantyFee;
    /**
     * 本次成功还款罚息
     */
    private Integer successInterest;
    /**
     * 本次成功还款滞纳金
     */
    private Integer successLateFee;
    /**
     * 本次成功还款提前结清手续费
     */
    private Integer successPrepaymentFee;

    /**
     * 还款成功明细
     */
    private List<RepayQueryResponse.RepayDetail> repayDetailList;

    /**
     * 还款方式
     */
    private RepayWay repayWay;

    /**
     * 银行卡号
     */
    private String cardNo;

    private OrderInfoResp orderInfoResp;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayDetail {
        /**
         * 当前分期
         */
        private Integer stage;

        /**
         * 实际入账金额
         */
        private Integer repayAmount;
        /**
         * 入账本金
         */
        private Integer principle;

        /**
         * 入账手续费
         */
        private Integer fee;

        /**
         * 入账滞纳金
         */
        private Integer lateFee;

        /**
         * 入账罚息
         */
        private Integer interest;

        /**
         * 入账保费
         */
        private Integer warrantyFee;

        /**
         * 入账提前结清手续费
         */
        private Integer earlySettleFee;

        private long resultTime;
    }

}
