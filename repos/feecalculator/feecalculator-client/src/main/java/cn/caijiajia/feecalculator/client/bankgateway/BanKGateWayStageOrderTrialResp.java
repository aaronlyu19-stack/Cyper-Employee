package cn.caijiajia.feecalculator.client.bankgateway;

import lombok.*;

import java.util.List;

/**
 * @desc：
 * @date：2019-06-25 18:07
 * @author：lujie
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BanKGateWayStageOrderTrialResp {
    //应还总金额
    private Integer repaymentTot;
    //总本金
    private Integer principal;
    //总利息
    private Integer interest;
    // 期数
    private Integer stageAmount;
    // 提前结清手续费
    private Integer earlySettleFee;
    //业务类型(无缝、导流)
    private String assetId;
    //利息范围
    private String IntRange;
    //总金额范围
    private String totRange;
    private List<StagePlan> stagePlans;
    private String feeRateDsp;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StagePlan {
        private Integer amount;
        private Integer principal;
        private Integer interest;
        private String repayDate;
    }
}
