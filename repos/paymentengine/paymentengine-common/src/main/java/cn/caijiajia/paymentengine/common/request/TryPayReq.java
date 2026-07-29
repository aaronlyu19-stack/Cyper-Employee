package cn.caijiajia.paymentengine.common.request;

import cn.caijiajia.paymentengine.common.enums.PayTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;

/**
 * Date:2018/12/13
 * Time:下午3:31
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

@ApiModel("支付中心之try接口请求参数")
public class TryPayReq {

    @ApiModelProperty(value = "支付类型", required = true)
    @NotNull(message = "payType 不能为空")
    private PayTypeEnum payType;

    @ApiModelProperty(value = "业务流水号", required = true)
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    @ApiModelProperty(value = "用户uid", required = true)
    @NotBlank(message = "uid 不能为空")
    private String uid;

    @ApiModelProperty(value = "支付值", required = true)
    @NotNull(message = "amount 不能为空")
    private Integer amount;

    @ApiModelProperty(value = "支付账户或卡号或uid", required = true)
    @NotEmpty(message = "payAccount不能为空")
    /*
     * 积分传uid
     * 余额传账户号
     * */
    private String payAccount;

    @ApiModelProperty(value = "积分支付请求参数")
    private PointCorePayReq pointCorePayReq;

    @ApiModelProperty(value = "余额支付请求参数")
    private BalancePayReq balancePayReq;
}
