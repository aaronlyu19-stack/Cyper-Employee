package cn.caijiajia.channelcore.entity.webvo.defaults.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.enums.Indicator;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author xun.wang
 * @description SigningCardRequest
 * @date 2020/7/17 2:18 下午
 */
@Data
public class SigningCardRequest  extends RestFulRequestBody {
	private static final long serialVersionUID = -1166810739038787274L;
	@NotBlank(message = "合作方用户id不能为空")
    private String userId;//
    @NotBlank(message = "申请流水号不能为空")
    private String requestNo;//	申请流水号
    @NotBlank(message = "卡号不能为空")
    private String cardNo;//	卡号
    @NotBlank(message = "短信流水号不能为空")
    private String  seqNo;//短信流水号
    @NotBlank(message = "验证码不能为空")
    private String  verifyCode;//验证码
    /**
     * 外部订单号
     */
    private String  thirdOrderNo;
    /**
     * 还款流水号
     */
    private String  repaySerial;

    /**
     * 授信流水号
     */
    private String applyNo;
    /**
     * 卡id
     */
    private String cardId;

    /**
     * 无uid绑卡签约
     */
    private Indicator signingCardWithoutUid;

}
