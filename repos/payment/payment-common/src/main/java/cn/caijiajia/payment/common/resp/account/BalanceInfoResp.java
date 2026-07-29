package cn.caijiajia.payment.common.resp.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "余额信息")
public class BalanceInfoResp {

    @ApiModelProperty(value = "银行交易日期")
    private Date bankTransactionDate;

    @ApiModelProperty(value = "账户余额，单位：分")
    private long accountBalance;

    @ApiModelProperty(value = "可用余额，单位：分")
    private long availableBalance;

    @ApiModelProperty(value = "冻结余额，单位：分")
    private long frozenBalance;

}
