package cn.caijiajia.payment.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 卡bin信息
 *
 * @version 1.0.0
 * @date 2021/9/22
 */
@Data
@ApiModel(description = "卡bin信息")
public class CardBinResp {
    @ApiModelProperty("卡bin")
    private String cardBin;

    @ApiModelProperty("卡类型")
    private String cardType;

    @ApiModelProperty("卡号长度")
    private int cardNoLength;

    @ApiModelProperty("发卡行编号")
    private String bankCode;

    @ApiModelProperty("发卡行名称")
    private String bankName;

    @ApiModelProperty("发卡行简称")
    private String bankShortName;

    @ApiModelProperty("银行缩写编码")
    private String bankAbbr;


}
