package cn.caijiajia.repayengine.common.req;

import cn.caijiajia.feecalculator.common.constant.RepayTrialTypeEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 还款试算REQ
 */
@Getter
@Setter
@Builder
@ApiModel(description = "还款试算请求定义")
@AllArgsConstructor
@NoArgsConstructor
public class RepayTrialCalculationReq {

    @ApiModelProperty(value = "用户id",required = true)
    private String uid;

    @ApiModelProperty(value = "试算类型：账单制，分期制")
    private RepayTrialTypeEnum repayTrialType;

    @ApiModelProperty(value = "分期计划列表,分期制必传")
    private List<String> stagePlanNoList;

    @ApiModelProperty(value = "人工扣款时传入还款金额,账单制必传")
    private Integer amount;


    /**
     * 账单制还款试算入参
     */
    @ApiModelProperty(value = "账单制入参")
    private BillRepayTrial billRepayTrial;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BillRepayTrial{

        @ApiModelProperty(value = "还款金额,账单制必传")
        private BusinessTypeEnum businesstype;

        @ApiModelProperty(value = "还款金额,账单制必传")
        private ProductEnum product;
    }

}
