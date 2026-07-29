package cn.caijiajia.fundcore.bo.clearing;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClearingLogDto {

    /**
     * 主键ID
     */
    private Long id;
    /**
     * 订单主键
     */
    private Long orderId;

    /**
     * 还款计划主键
     */
    private Long repayPlanId;

    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 资金方
     */
    private String fund;

    /**
     * 资产包
     */
    private String assetId;

    /**
     * 分期号
     */
    private Integer stageNo;

    /**
     * 总期数
     */
    private Integer totalStage;

    /**
     * 原始应还本金
     */
    private Integer origDuePrincipal;

    /**
     * 原始应还利息
     */
    private Integer origDueInterest;

    /**
     * 原始应还保费
     */
    private Integer origDueCharge;

    /**
     * 应还本金
     */
    private Integer duePrincipal;

    /**
     * 应还利息
     */
    private Integer dueInterest;

    /**
     * 应还保费
     */
    private Integer dueCharge;

    /**
     * 清算类型 LEND 放款清算 REPAY 还款清算
     */
    private String clearType;

    /**
     * 放款日期
     */
    private String lendDate;

    /**
     * 更新版本号
     */
    private Integer version;

}
