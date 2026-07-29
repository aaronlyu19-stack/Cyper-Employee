package cn.caijiajia.payment.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 支持绑卡的银行信息
 * @version 1.0.0
 * @date 2021/11/3
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "支持绑卡的银行信息")
public class BindCardBankInfo {

    @ApiModelProperty(value = "发卡银行ID", example = "101")
    private String bankId;

    @ApiModelProperty(value = "银行名称", example = "工商银行")
    private String bankName;

    @ApiModelProperty(value = "银行logo地址", example = "https://pay0.dxmstatic.com/cdn-www.dxmpay.com/css/android/images/ic_4002.png")
    private String bankIconUrl;

    @ApiModelProperty(value = "卡类型", example = "DEBIT")
    private String cardType;

    @ApiModelProperty(value = "发卡行code，同一家银行不同的卡类型对应两个 BankCode", example = "4002")
    private String bankCode;

    @ApiModelProperty(value = "绑卡类型")
    private String bindType;

    @ApiModelProperty(value = "支付渠道")
    private String payChannel;

}
