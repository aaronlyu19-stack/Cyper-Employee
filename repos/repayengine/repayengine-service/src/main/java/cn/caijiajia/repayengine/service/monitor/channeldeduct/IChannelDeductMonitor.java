package cn.caijiajia.repayengine.service.monitor.channeldeduct;

import cn.caijiajia.repayengine.service.monitor.channeldeduct.dto.DeductResultNoticeInput;

/**
 * @author liMingLiang
 * @date 2020/7/15
 */
public interface IChannelDeductMonitor {

    /**
     * 扣款结果通知
     */
    void deductResultNotice(DeductResultNoticeInput input);
}
