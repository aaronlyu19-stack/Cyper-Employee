package cn.caijiajia.payment.common.req.creditcard;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author chencheng
 * @date 2017/10/20
 */
@JsonAutoDetect
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class CreditCardRepayV2Req {

    @NotBlank(message = "bizSerial 不能为空")
    @ApiModelProperty("业务流水号")
    private String bizSerial;

    @NotBlank(message = "uid 不能为空")
    @ApiModelProperty("uid")
    private String uid;

    @NotBlank(message = "creditCardNo 不能为空")
    @ApiModelProperty("信用卡号")
    private String creditCardNo;

    @NotBlank(message = "debitCardNo 不能为空")
    @ApiModelProperty("储蓄卡号")
    private String debitCardNo;

    @NotNull(message = "repayAmount 不能为空")
    @ApiModelProperty("用户信用卡实际还款金额「单位分」")
    private Integer repayAmount;

    @ApiModelProperty("用户储蓄卡实际扣款金额「单位分」")
    private Integer deductAmount;

    @ApiModelProperty("营销补贴金额，包括优惠券金额等「单位分」")
    private Integer discountAmount;

    @ApiModelProperty("向用户收取的手续费金额「单位分」")
    private Integer feeAmount;

    @NotNull(message = "channel 不能为空")
    @ApiModelProperty("信用卡还款渠道")
    private CreditCardPayChannel channel;
}
