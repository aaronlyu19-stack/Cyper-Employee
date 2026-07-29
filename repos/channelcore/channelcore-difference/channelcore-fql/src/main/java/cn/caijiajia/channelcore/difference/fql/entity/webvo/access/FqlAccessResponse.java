package cn.caijiajia.channelcore.difference.fql.entity.webvo.access;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

/**
 * 撞库响应
 *
 * @author admin
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlAccessResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -1805708950282803642L;
    /**
     * 撞库结果
     * 1-撞库通过
     * <p>
     * 2-撞库失败
     */
    private Integer checkState;

    /**
     * 失败原因
     * 撞库失败场景下必填：
     * <p>
     * 1-已注册
     * <p>
     * 2-已授信
     * <p>
     * 3-黑名单或已冻结
     */
    private Integer failReasonType;

}
