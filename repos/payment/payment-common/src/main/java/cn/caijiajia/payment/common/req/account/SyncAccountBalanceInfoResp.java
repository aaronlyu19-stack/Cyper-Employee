package cn.caijiajia.payment.common.req.account;

import cn.caijiajia.payment.common.resp.paymgr.account.AccountBalanceVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 同步账户最新余额响应
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "同步账户最新余额响应")
public class SyncAccountBalanceInfoResp {

    /**
     * 账户余额信息
     */
    @ApiModelProperty("账户余额信息")
    private AccountBalanceVo accountBalanceVo;

}
