package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.credit;

import javax.validation.constraints.NotBlank;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

/**
 * <pre>
 * 用户额度查询请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcfqQueryLimitRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 8640831037899937009L;
    /**
     * 用户id
     */
    @NotBlank(message = "用户id不能为空")
    private String userId;

}
