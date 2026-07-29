package cn.caijiajia.payment.common.resp.creditcard;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 信用卡还款交易签约
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CreditCardPreSignCardResp extends CreditCardBaseResp {

    @ApiModelProperty("是否需要验证动码，可null")
    private Boolean verifyVcode;

    @ApiModelProperty("短信验证流水号，可为null，但是当需要验动码时，该字段不可null")
    private String seqNo;

    @ApiModelProperty("扩展信息，当前返回银联信用卡签约页面")
    private String extend;
}
