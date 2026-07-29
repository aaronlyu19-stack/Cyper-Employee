package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.bankgateway.common.bo.AmountComponentBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * AMC模式的试算信息
 * @author liangboran
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FundAmcTrialInfo {

    @ApiModelProperty("总本金")
    private Integer totalPrincipal;

    @ApiModelProperty("总利息")
    private Integer totalInterest;

    @ApiModelProperty("利率")
    private String ratioYear;

    @ApiModelProperty("权益分期计划")
    private List<FundTrialStagePlanInfo> stagePlanInfoList;


    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "分期计划信息")
    public static class FundTrialStagePlanInfo {
        @ApiModelProperty(value = "期次")
        private Integer stage;

        @ApiModelProperty(value = "本金")
        private Integer principal;

        @ApiModelProperty(value = "利息")
        private Integer interest;

        @ApiModelProperty(value = "还款日")
        private String repayDate;

        @ApiModelProperty(value = "金额组成成分")
        private List<AmountComponentBo> componentList;
    }


}
