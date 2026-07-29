package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("卡片信息")
public class CreditCardInfoReq {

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

    /**
     * 还款日期
     */
    @ApiModelProperty("还款日期")
    private String repaymentDay;//card

    /**
     * 额度
     */
    @ApiModelProperty("额度")
    private String limit;//card

    /**
     * 卡照片
     */
    @ApiModelProperty("卡照片")
    private ImageInfoReq cardPic;//card

    @ApiModelProperty("银行卡预留手机号")
    private String reservedMobile;
}

