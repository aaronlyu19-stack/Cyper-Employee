package cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ZhxRepayResultRequest extends RestFulRequestBody {

    /**
     * 你一定奇怪为什么会有这个对象本身的一个List，他是因为有历史原因的。
     * 2025.θ1.15因为线下还款会一次还多笔，所以这里的requestList是为了兼容线下还款的多笔还款，然后这个项目本身的基类又只支持单object(非集合），所以加了一个List<自己>
     *后续业务代码也会兼容，因为是消息体，可能旧消息没有requestList对象，新消息又有，所以业务代码会兼容这种情况
     */
    private List<ZhxRepayResultRequest> zhxRepayResultRequestList;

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
    private String result;
    private String reasonCode;
    private String reasonMsg;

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
