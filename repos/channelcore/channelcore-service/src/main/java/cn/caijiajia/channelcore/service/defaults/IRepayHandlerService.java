package cn.caijiajia.channelcore.service.defaults;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 15:31
 */
public interface IRepayHandlerService {
    DefaultResponseBody repaySubmit(RepaySubmitRequest request);
}
