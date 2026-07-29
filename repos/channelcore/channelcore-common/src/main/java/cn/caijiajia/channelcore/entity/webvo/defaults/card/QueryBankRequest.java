package cn.caijiajia.channelcore.entity.webvo.defaults.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 查询银行列表请求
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
public class QueryBankRequest extends RestFulRequestBody {
    private static final long serialVersionUID = -7012232642232553357L;

    /**
     * 用户id
     */
    @NotBlank(message = "用户id不能为空")
    private String userId;

}
