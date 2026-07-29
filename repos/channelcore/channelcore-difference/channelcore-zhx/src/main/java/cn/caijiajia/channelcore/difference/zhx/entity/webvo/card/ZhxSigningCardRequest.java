package cn.caijiajia.channelcore.difference.zhx.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhxSigningCardRequest  extends RestFulRequestBody {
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
}
