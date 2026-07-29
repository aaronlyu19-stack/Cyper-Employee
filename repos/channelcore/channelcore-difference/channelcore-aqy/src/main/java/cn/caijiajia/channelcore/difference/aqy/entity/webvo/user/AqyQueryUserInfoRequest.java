package cn.caijiajia.channelcore.difference.aqy.entity.webvo.user;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 用户信息查询请求
 * </pre>
 *
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqyQueryUserInfoRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 2984161103161954753L;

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
