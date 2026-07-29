package cn.caijiajia.channelcore.entity.webvo.defaults.Lend;

import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.constants.enums.TrackingStatus;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author wuxiaoxing
 * @date 2024/12/12 14:15
 */
@Data
@Accessors(chain = true)
public class TrackingBo {
    private String uid;
    private String channel;
    private TrackingStatus status;
    private String desc;
    private LendBizActionCode lendBizActionCode;
    private String bizCode;
    private Long startTime;
    private String loanLifeToken;
}
