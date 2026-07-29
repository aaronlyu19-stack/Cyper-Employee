package cn.caijiajia.repayfront.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @description: 还款规则响应对象
 * @author: wuqingwu
 * @create: 2023/09/19 11:36
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还款规则响应")
public class RepayRuleConfResp {

    @ApiModelProperty("资方")
    private String assetBank;

    @ApiModelProperty("资金包")
    private String assetId;

    @ApiModelProperty("当期到期plan-单期提交")
    private Boolean expireRepay;

    @ApiModelProperty("当期plan-单期提前提交")
    private Boolean earlyRepay;

    @ApiModelProperty("当期plan-单期提前提交，时间限制")
    private Integer earlyRepayLimitDays;

    @ApiModelProperty("逾期前部分还款")
    private Boolean appBeforePartRepayExceed;

    @ApiModelProperty("最后一期的提前结清")
    private Boolean clearEarlyOnlyLastPlan;

    @ApiModelProperty("是否有提前结清违约金")
    private Boolean containClearEarlyFee;

    @ApiModelProperty("对资结清前是否支持兜底扣")
    private Boolean fundSettlePocketDeduction;

    @ApiModelProperty("放款日后不可还款天数")
    private Integer repayLimitDay;

    @ApiModelProperty("还款多黑暗期规则")
    private List<MultiRepayDarkVo> multiRepayDarkVoList;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel(description = "还款多黑暗期规则")
    public static class MultiRepayDarkVo{
        @ApiModelProperty("还款黑暗期开始日期")
        private String repayDarkStartDate;

        @ApiModelProperty("还款黑暗期开始时间")
        private String repayDarkStartTime;

        @ApiModelProperty("还款黑暗期结束日期")
        private String repayDarkEndDate;

        @ApiModelProperty("还款黑暗期结束时间")
        private String repayDarkEndTime;
    }

}
