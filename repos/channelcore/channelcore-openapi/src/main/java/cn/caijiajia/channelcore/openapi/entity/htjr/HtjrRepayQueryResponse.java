package cn.caijiajia.channelcore.openapi.entity.htjr;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * 还款结果查询响应
 *
 * @author wuxiaoxing
 * @date 2024/3/11 17:43
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HtjrRepayQueryResponse extends DefaultResponseBody {

    private static final long serialVersionUID = 5115702631028464052L;
    /**
     * 还款外部单号
     */
    private String outOrderNo;
    /**
     * 还款状态
     * REPAYING还款中
     * FAIL还款失败
     * SUCCESS还款成功
     * PART部分成功
     */
    private String repayStatus;
    /**
     * 成功：返回‘success'
     * 还款失败：返回失败原因
     */
    private String repayResult = "success";
    /**
     * 还款失败码
     */
    private String failCode;
    /**
     * 还款总金额
     */
    private Integer repayAmount;
    /**
     * 还款优惠总金额
     * 若无则返回0
     */
    private Integer reductionAmount = 0;
    /**
     *优惠劵码
     */
    private String couponNo;
    /**
     * 还款结果明细
     */
    private List<RepayResult> repayResultList;

    private String repayWay;

    private String transNo;

    private String userId;

    /**
     * 还款结果明细
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayResult implements Serializable {
        private static final long serialVersionUID = 8582946434568627560L;
        /**
         * 借款外部订单号	合作方的借款订单号
         */
        private String outOrderNo;
        /**
         * 借据还款金额	借据发起还款的金额，若【部分成功】，则传实扣金额，单位：分
         */
        private Integer amount;
        /**
         * 还款期次明细	还款计划明细：RepayPlanItem
         */
        private List<HtjrRepayPlanItem> repayItems;
        /**
         * 还款状态	SUCCESS 成功
         * REPAYING 还款中
         * FAIL 失败
         * PART 部分成功（需与OPPO方协商）
         */
        private String status;
        /**
         * 还款结果	失败返回失败原因
         */
        private String result;

    }
}
