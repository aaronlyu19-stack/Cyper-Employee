package cn.caijiajia.feecalculator.common.v2.resp.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author zhangxin
 * @date 2020-10-29 10:29
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BankIncomeTrialResp {

    @ApiModelProperty("入账详情")
    private List<IncomeDetailByDeduct> incomeDetailByDeducts;

    @ApiModelProperty("还款日期")
    private Date repayDate;
}
