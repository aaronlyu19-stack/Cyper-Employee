package cn.caijiajia.channelcoreapi.service.repay.personalized;

import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;

import java.util.List;

/**
 * 还款个性化通知服务
 *
 * @author liuchenglong
 * @date 2025-07-22 12:09
 */
public interface IRepayPersonalizedNoticeService {

    /**
     * 还款结果通知渠道方
     *
     * @param repayRecord 还款纪录
     * @param repayConfig 还款配置
     * @return true-全部推送成功，false-存在推送失败
     */
    boolean repayNotice(RepayRecordBO repayRecord, RepayConfig repayConfig);

    /**
     * 支持的渠道
     *
     * @return 支持的渠道
     */
    List<String> supportChannels();
}
