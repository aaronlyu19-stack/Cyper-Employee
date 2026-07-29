package cn.caijiajia.accountingoperation.common.dto;

import lombok.*;

import java.util.Date;
import java.util.List;


/**
 * @Author: Xia Yu
 * @Description: 协商还款试算结果
 * @Date:Create: in 2023/11/16 13:36
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class NegotiateRepayTrialDto {
    /**
     * 订单剩余未还总金额
     */
    private Integer leftAmount;

    /**
     * 订单协商金
     */
    private Integer negotiateAmount;

    /**
     * 协商还款计划(协商还款计划试算时返回)
     */
    private List<NegotiateStagePlanInfo> negotiateStagePlan;

    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    public static class NegotiateStagePlanInfo {
        /**
         * 期数
         */
        private Integer stageNo;

        /**
         * 总金额
         */
        private Integer totalAmount;

        /**
         * 还款日期
         */
        private Date repaymentDate;
    }

}
