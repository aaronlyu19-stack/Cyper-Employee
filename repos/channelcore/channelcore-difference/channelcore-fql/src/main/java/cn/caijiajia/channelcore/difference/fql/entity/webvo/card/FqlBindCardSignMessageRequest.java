package cn.caijiajia.channelcore.difference.fql.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author wuxiaoxing
 * @date 2023/4/4 19:14
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FqlBindCardSignMessageRequest extends RestFulRequestBody {
    private static final long serialVersionUID = -2603311257348681862L;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String openId;

    /**
     * 授信流水号
     */
    @NotBlank(message = "合作方授信流水号不能为空")
    private String creditFlowId;

    /**
     * 场景
     * 1-借款
     * 2-还款
     */
    @NotNull(message = "场景不能为空")
    private Integer scene;

    /**
     *
     */
    @NotBlank(message = "短信验证码不能为空")
    private String validCode;

    /**
     *
     */
    @NotBlank(message = "token不能为空")
    private String token;


}
