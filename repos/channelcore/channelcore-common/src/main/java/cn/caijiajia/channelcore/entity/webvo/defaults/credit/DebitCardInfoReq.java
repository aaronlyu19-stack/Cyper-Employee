package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DebitCardInfoReq {
    /**
     * 卡号
     */
    @ApiModelProperty("卡号")
    private String cardNo;//card

    @ApiModelProperty("cardType卡类型")
    private String cardType;

    /**
     * 银行名称
     */
    @ApiModelProperty("银行名称")
    private String bankName;//card

    @ApiModelProperty("银行卡预留手机号")
    private String reservedMobile;
}
