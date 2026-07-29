package cn.caijiajia.channelcore.difference.aqy.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 查询银行列表请求
 * </pre>
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqyQueryBankRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -5684961646564355437L;

    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String userId;

}
