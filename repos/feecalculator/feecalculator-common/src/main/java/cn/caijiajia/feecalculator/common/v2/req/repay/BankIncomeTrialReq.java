package cn.caijiajia.feecalculator.common.v2.req.repay;

import cn.caijiajia.feecalculator.common.req.repay.IncomeTrialByDeduct;
import cn.caijiajia.feecalculator.common.v2.bo.BankIncomeTrialOrder;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author zhangxin
 * @date 2020-10-29 09:56
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BankIncomeTrialReq {

    @ApiModelProperty("还款流水号")
    private String repaySerial;

    @ApiModelProperty("还款日期")
    @NotNull(message = "还款日期不能为空")
    private Date repayDate;

    @ApiModelProperty("扣款单明细")
    @NotEmpty(message = "扣款单不能为空")
    @Valid
    private List<IncomeTrialByDeduct> incomeTrialByDeducts;

    @ApiModelProperty("订单明细")
    @NotEmpty(message = "订单明细不能为空")
    @Valid
    private List<BankIncomeTrialOrder> incomeTrialOrders;





}
