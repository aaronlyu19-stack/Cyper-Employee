package cn.caijiajia.fundcore.bo.reconv2;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClearingSettlementPlanSummaryMqBo {

    /**
     * 业务日期
     */
    private String bizDate;

    /**
     * 资方
     */
    private String bank;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 结算标
     */
    private String actualLabel;

    /**
     * 分期变更总数
     */
    private Integer stageTotal;

    /**
     * 对账发生额
     */
    private Long reconChangeTotalAmt;
}
