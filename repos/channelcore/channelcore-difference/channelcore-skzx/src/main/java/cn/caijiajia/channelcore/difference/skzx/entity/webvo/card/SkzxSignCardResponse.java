package cn.caijiajia.channelcore.difference.skzx.entity.webvo.card;

import cn.caijiajia.channelcore.difference.skzx.constants.CommonResult;
import cn.caijiajia.channelcore.difference.skzx.constants.card.SignCardReasonCode;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import javax.validation.constraints.NotBlank;


/**
 * <pre>
 * 360数科智信绑卡签约响应
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkzxSignCardResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -7452189637933962761L;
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
     * 签约状态
     *
     * @see CommonResult
     */
    private String verifyResult;
    /**
     * 原因码
     * @see SignCardReasonCode
     */
    private String reasonCode;
    /**
     * 原因描述
     */
    private String reasonMsg;

}
