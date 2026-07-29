package cn.caijiajia.channelcore.difference.aqy.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/2/10 15:25
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayInfo extends RestFulRequestBody {

    private static final long serialVersionUID = 4596376061083630307L;
    /**
     * 还款金额
     */
    private Integer repayAmount;
    /**
     * 还款状态
     */
    private String repayStatus;
    /**
     * 成功扣款金额
     */
    private Integer successAmount;
    /**
     * 失败扣款金额
     */
    private Integer failureAmount;
    /**
     * 还款入账明细
     */
    private List<RepayDetail> repayDetailList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayDetail {
        /**
         * 期数
         */
        private Integer stageNo;
        /**
         * 还款总金额
         */
        private Integer repayAmount;
        /**
         * 还款本金
         */
        private Integer principal;
        /**
         * 还款利息
         */
        private Integer fee;
        /**
         * 还款滞纳金
         */
        private Integer lateFee;
        /**
         * 还款罚息
         */
        private Integer interest;
        /**
         * 还款担保费
         */
        private Integer warrantyFee;
        /**
         * 还款提前结清手续费
         */
        private Integer earlySettleFee;
    }
}
