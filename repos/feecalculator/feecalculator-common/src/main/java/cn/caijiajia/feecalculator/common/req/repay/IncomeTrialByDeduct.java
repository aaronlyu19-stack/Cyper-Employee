package cn.caijiajia.feecalculator.common.req.repay;

import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author yinjiaqi
 * @Date 2019/8/31 18:59
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class IncomeTrialByDeduct {

    @ApiModelProperty("扣款流水号")
    private String incomeSerial;

    @ApiModelProperty("流水号，响应原样返回")
    private String bizSerial;

    @ApiModelProperty("还款总金额")
    @NotNull
    @Min(0)
    private Integer repayAmount;

    @ApiModelProperty("扣款单入账顺序")
    private Integer incomeOrder;

    @ApiModelProperty("还款成分列表")
    private List<ComponentsEnum> repayComponents;




}
