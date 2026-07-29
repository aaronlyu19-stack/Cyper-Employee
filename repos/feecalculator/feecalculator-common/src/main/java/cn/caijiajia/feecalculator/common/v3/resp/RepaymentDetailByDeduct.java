package cn.caijiajia.feecalculator.common.v3.resp;

import cn.caijiajia.feecalculator.common.constant.TrialDeductTypeEnum;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author yinjiaqi
 * @Date 2019/8/31 19:03
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepaymentDetailByDeduct {

    @ApiModelProperty("流水号，响应原样返回")
    private String bizSerial;

    @ApiModelProperty("银行卡单、溢缴款单")
    private TrialDeductTypeEnum type;

    @ApiModelProperty("本次还款优惠券抵用金额")
    private Integer couponUseAmount;

    @ApiModelProperty("入账试算结果列表")
    private List<IncomeOrderTrialFeign> repaymentOrderInfos;

    private Integer incomeOrder;
}
