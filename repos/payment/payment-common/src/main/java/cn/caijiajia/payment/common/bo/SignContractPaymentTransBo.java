package cn.caijiajia.payment.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 后期需统计外部使用情况，待废弃
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("签约验卡交易记录返回结构体")
public class SignContractPaymentTransBo {

    @ApiModelProperty("UID")
    private String uid;

    @ApiModelProperty("支付类型code")
    public String transType;

    @ApiModelProperty("支付类型中文名称")
    public String transTypeZh;

    @ApiModelProperty("支付渠道")
    private String thirdPartyChannel;

    @ApiModelProperty("支付渠道名称")
    private String thirdPartyChannelName;

    @ApiModelProperty("支付商户号")
    private String merchId;

    @ApiModelProperty("签约流水号")
    private String preTransSerial;

    @ApiModelProperty("签约结果(SUCCESS,FAILED,UNKNOWN)")
    private String result;

    @ApiModelProperty("签约结果中文翻译")
    private String resultZh;

    @ApiModelProperty("失败原因")
    private String thirdPartyMessage;

    @ApiModelProperty("创建时间")
    private Date createdAt;
    @ApiModelProperty("更新时间")
    private Date updatedAt;

    @ApiModelProperty("银行名称")
    private String bankName;

    @ApiModelProperty("银行卡号")
    private String cardNo;

    @ApiModelProperty("预留手机号")
    private String mobile;
}
