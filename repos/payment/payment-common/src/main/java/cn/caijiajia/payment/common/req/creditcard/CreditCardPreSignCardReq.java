package cn.caijiajia.payment.common.req.creditcard;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 信用卡还款交易签约
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@Data
public class CreditCardPreSignCardReq {

    @NotBlank(message = "uid 不能为空")
    @ApiModelProperty("uid")
    private String uid;

    @NotBlank(message = "bizSerial 不能为空")
    @ApiModelProperty("业务流水号")
    private String bizSerial;

    @NotBlank(message = "mobile 不能为空")
    @ApiModelProperty("银行预留手机号")
    private String mobile;

    @NotBlank(message = "cardNo 不能为空")
    @ApiModelProperty("储蓄卡号")
    private String cardNo;

    @NotBlank(message = "idNo 不能为空")
    @ApiModelProperty("身份证号")
    private String idNo;

    @NotBlank(message = "userName 不能为空")
    @ApiModelProperty("真实姓名")
    private String userName;

    @NotNull(message = "channel 不能为空")
    @ApiModelProperty("信用卡还款渠道")
    private CreditCardPayChannel channel;
}
