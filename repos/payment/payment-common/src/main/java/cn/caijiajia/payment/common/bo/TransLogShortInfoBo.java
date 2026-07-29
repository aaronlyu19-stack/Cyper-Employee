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
@ApiModel("交易记录")
@Deprecated
public class TransLogShortInfoBo {

    @ApiModelProperty("用户id")
    private String uid;

    @ApiModelProperty("业务流水号")
    private String bizSerial;

    @ApiModelProperty("交易类型code")
    public String transType;

    @ApiModelProperty("交易类型中文名称")
    public String transTypeZh;

    @ApiModelProperty("支付渠道")
    private String thirdPartyChannel;

    @ApiModelProperty("支付渠道名称")
    private String thirdPartyChannelName;

    @ApiModelProperty("商户号")
    private String merchId;

    @ApiModelProperty("支付流水号")
    private String merchSerial;

    @ApiModelProperty("金额")
    private BigDecimal amount;

    @ApiModelProperty("交易结果code")
    private String result;

    @ApiModelProperty("交易结果中文名称")
    private String resultZh;

    @ApiModelProperty("渠道方交易结果描述")
    private String message;

    @ApiModelProperty("业务code")
    private String bizCode;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("交易结束时间")
    private Date finishAt;

    @ApiModelProperty("更新时间")
    private Date updatedAt;

    @ApiModelProperty("银行名称")
    private String bankName;

    @ApiModelProperty("支付卡号")
    private String cardNo;

    @ApiModelProperty("预留手机号")
    private String mobile;
}
