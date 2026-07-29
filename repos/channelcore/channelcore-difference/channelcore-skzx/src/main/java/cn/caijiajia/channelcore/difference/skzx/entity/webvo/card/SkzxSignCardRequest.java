package cn.caijiajia.channelcore.difference.skzx.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 360数科智信绑卡签约请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkzxSignCardRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -6808396490080001326L;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String userId;
    /**
     * 绑卡申请单号
     */
    @NotBlank(message = "绑卡申请单号不能为空")
    private String certificationApplyNo;
    /**
     * 短信流水号
     */
    @NotBlank(message = "短信流水号不能为空")
    private String cdKey;
    /**
     * 短信验证码
     */
    @NotBlank(message = "短信验证码不能为空")
    private String verificationCode;

}
