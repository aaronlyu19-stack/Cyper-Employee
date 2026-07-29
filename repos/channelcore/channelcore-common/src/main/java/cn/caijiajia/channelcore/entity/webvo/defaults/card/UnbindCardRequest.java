package cn.caijiajia.channelcore.entity.webvo.defaults.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 解绑卡请求
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnbindCardRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -6318026874360527513L;
    private String requestNo;
    private String userId;//
    @NotBlank(message = "授信流水号不能为空")
    private String applyNo;//	申请流水号
    @NotBlank(message = "卡号不能为空")
    private String cardNo;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 内部uid
     */
    private String uid;
    /**
     * 内部cardId
     */
    private String cardId;

}
