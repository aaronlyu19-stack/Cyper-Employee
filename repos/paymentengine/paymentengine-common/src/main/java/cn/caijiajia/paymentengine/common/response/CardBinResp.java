package cn.caijiajia.paymentengine.common.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 卡bin信息
 * @version 1.0.0
 * @date 2021/9/22
 */
@Data
@ApiModel(description = "卡bin信息")
public class CardBinResp {
    @ApiModelProperty(value = "卡bin",example = "01020344")
    private String cardBin;

    @ApiModelProperty(value = "卡类型,CREDIT：信用卡，DEBIT：储蓄卡",example = "CREDIT")
    private String cardType;

    @ApiModelProperty(value = "卡号长度",example = "16")
    private int cardNoLength;

    @ApiModelProperty(value = "发卡行编号",example = "01020344")
    private String bankCode;

    @ApiModelProperty(value = "发卡行名称",example = "中国工商银行")
    private String bankName;

    @ApiModelProperty(value = "发卡行名称简称",example = "工商银行")
    private String bankShortName;

    @ApiModelProperty(value = "银行缩写编码",example = "ICBC")
    private String bankAbbr;

}
