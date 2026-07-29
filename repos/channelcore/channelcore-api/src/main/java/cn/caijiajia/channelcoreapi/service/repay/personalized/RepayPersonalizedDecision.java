package cn.caijiajia.channelcoreapi.service.repay.personalized;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 个性化还款
 *
 * @author liuchenglong
 * @date 2025-07-22 12:13
 */
@Component
public class RepayPersonalizedDecision {

    @Autowired
    private List<IRepayPersonalizedNoticeService> repayPersonalizedNoticeServices;

    /**
     * 获取渠道对应的个性还款通知实现
     *
     * @param channel 渠道
     * @return 渠道对应的个性还款通知实现
     */
    public IRepayPersonalizedNoticeService fetchRepayPersonalizedNotice(String channel) {
        if (CollectionUtils.isEmpty(repayPersonalizedNoticeServices)) {
            return null;
        }
        for (IRepayPersonalizedNoticeService repayPersonalizedNoticeService : repayPersonalizedNoticeServices) {
            if (CollectionUtils.isEmpty(repayPersonalizedNoticeService.supportChannels())) {
                return null;
            }
            if (repayPersonalizedNoticeService.supportChannels().contains(channel)) {
                return repayPersonalizedNoticeService;
            }
        }
        return null;
    }
}
