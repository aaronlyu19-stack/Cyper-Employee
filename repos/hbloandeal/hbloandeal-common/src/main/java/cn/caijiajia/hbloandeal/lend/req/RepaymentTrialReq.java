package cn.caijiajia.hbloandeal.lend.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepaymentTrialReq {

    private String uid;

    @ApiModelProperty("还款列表（订单或分期）")
    private List<String> repayList;

    @ApiModelProperty("账期列表")
    private List<String> billCycleList;

    @ApiModelProperty("账期制by账单提交的账单号列表")
    private List<String> dcpRepayOrderList;

    @ApiModelProperty("还款产品")
    private String productType;

    @ApiModelProperty("还享花还款产品账期类型")
    private String enjoyPayType;

    @ApiModelProperty("还款金额")
    private Integer repayAmount;

    @ApiModelProperty("溢缴款金额")
    private Integer overpaymentAmount;
}
