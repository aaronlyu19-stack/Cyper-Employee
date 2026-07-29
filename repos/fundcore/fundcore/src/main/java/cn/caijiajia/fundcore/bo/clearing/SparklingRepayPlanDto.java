package cn.caijiajia.fundcore.bo.clearing;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;
/**
 * @author MJC
 * @create 2021/8/30
 * @desc sparkling 还款计划信息
 **/
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SparklingRepayPlanDto {

    @ApiModelProperty("资金方")
    private String bank;

    @ApiModelProperty("资产包")
    private String assetId;

    @ApiModelProperty("订单号")
    private String stageOrderNo;

    @ApiModelProperty("还款计划")
    private List<SparklingRepayPlanDto.SparklingRepayPlanAmountItemBo> amountItemBos;

    @ApiModelProperty("应打标 compensatory 应代偿 buyback 应回购 claim 应理赔")
    private String dueLabel;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SparklingRepayPlanAmountItemBo {

        @ApiModelProperty("期号")
        private Integer stageNo;

        @ApiModelProperty("本金")
        private Integer principal;

        @ApiModelProperty("利息")
        private Integer interest;

        @ApiModelProperty("保费")
        private Integer charge;

        @ApiModelProperty("手续费")
        private Integer fee;

        @ApiModelProperty("罚息")
        private Integer penalty;

        @ApiModelProperty("逾期违约金")
        private Integer breachOverdue;

        @ApiModelProperty("提前结清违约金")
        private Integer breachEarlySettle;

        @ApiModelProperty("减免金额")
        private Integer reduAmount;

        @ApiModelProperty("应结算日期")
        private String repaidDate;
    }
}
