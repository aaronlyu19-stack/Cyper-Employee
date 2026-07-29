package cn.caijiajia.channelcore.difference.fql.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 查询银行列表请求
 * </pre>
 * @author admin
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FqlQueryBankRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -4229867069341575L;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String openId;

    /**
     * 授信流水号
     */
    private String creditFlowId;

}
