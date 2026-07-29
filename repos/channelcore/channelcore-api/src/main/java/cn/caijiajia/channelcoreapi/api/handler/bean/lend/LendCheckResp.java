package cn.caijiajia.channelcoreapi.api.handler.bean.lend;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.constants.lend.LendCheckStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 借款前置检查响应参数
 *
 * @author liuchenglong
 * @date 2025-02-14 16:33
 */
@Getter
@Setter
@Accessors(chain = true)
public class LendCheckResp extends BaseResp {

    private static final long serialVersionUID = -3107280176023040375L;
    /**
     * 借款校验状态
     */
    private LendCheckStatus lendCheckStatus;

    /**
     * 管制码失效时间
     */
    private LocalDateTime blockExpireTime;

}
