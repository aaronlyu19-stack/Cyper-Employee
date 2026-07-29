package cn.caijiajia.channelcore.difference.fql.entity.notify;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

/**
 * @author wuxiaoxing
 * @date 2023/7/12 14:30
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlAccountStateNotify extends RestFulRequestBody {
    private static final long serialVersionUID = 2961405930946615205L;

    /**
     * 用户ID
     * 作为用户唯一标识；
     * 长度限制为40个字符；
     */
    private String openId;

    /**
     * 用户账户状态
     * 1-正常
     * 2-冻结
     * 3-注销
     */
    private Integer userState;

    /**
     * 调整原因
     */
    private String reason;

}
