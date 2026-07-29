package cn.caijiajia.payment.common.req.paymgr.account;

import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 查询银行账号信息
 */
@Data
@ApiModel(value = "查询银行账号信息")
public class QueryAccountBankCardInfoReq {

    @ApiModelProperty(value = "账户类型", required = true)
    @NotNull(message = "账户类型不能为空")
    private AccountTypeV2Enum accountTypeV2Enum = AccountTypeV2Enum.BANK;

    @ApiModelProperty(value = "银行编码", required = true)
    @NotNull(message = "银行编码")
    private String bankCode;

}
