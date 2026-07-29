package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.user;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 用户信息查询请求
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
public class TcfqQueryUserInfoRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 7678066512276425688L;
    /**
     * 用户id
     */
    @NotBlank(message = "用户id不能为空")
    private String userId;
    /**
     * 授信申请流水号
     */
    private String applyNo;
}
