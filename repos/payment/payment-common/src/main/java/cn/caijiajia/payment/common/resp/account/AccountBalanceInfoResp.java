package cn.caijiajia.payment.common.resp.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "账户余额信息")
public class AccountBalanceInfoResp {

    @ApiModelProperty(value = "账户信息")
    private AccountInfoResp accountInfoResp;

    @ApiModelProperty(value = "余额信息")
    private BalanceInfoResp balanceInfoResp;
    
}
