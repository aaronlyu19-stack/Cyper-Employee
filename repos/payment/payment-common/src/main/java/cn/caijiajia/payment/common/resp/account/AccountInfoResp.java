package cn.caijiajia.payment.common.resp.account;

import cn.caijiajia.payment.common.enums.CurrencyEnum;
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
@ApiModel(value = "账户信息")
public class AccountInfoResp {

    /**
     * 账户号
     */
    @ApiModelProperty(value = "账号")
    private String accountNo;

    /**
     * 账户名称
     */
    @ApiModelProperty(value = "账户名称")
    private String accountName;

    /**
     * 账户开户行编码
     */
    @ApiModelProperty(value = "账户开户行编码")
    private String bankType;

    /**
     * 币种
     * {@link CurrencyEnum}
     */
    @ApiModelProperty(value = "币种", example = "[{\"code\":\"CNY\",\"message\":\"人民币\"},{\"code\":\"HKD\",\"message\":\"港币\"},{\"code\":\"USD\",\"message\":\"美元\"}]")
    private String currency;
}
