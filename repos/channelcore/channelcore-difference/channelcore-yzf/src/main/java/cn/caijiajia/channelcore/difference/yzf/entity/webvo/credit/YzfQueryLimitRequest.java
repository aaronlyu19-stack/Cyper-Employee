package cn.caijiajia.channelcore.difference.yzf.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 用户额度查询请求
 * </pre>
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YzfQueryLimitRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -1564806017897730641L;
    /**
     * 用户id
     */
    @NotBlank(message = "用户id不能为空")
    private String userId;

}
