package cn.caijiajia.channelcore.service.defaults;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 15:18
 */
public interface ILendHandlerService {
    DefaultResponseBody lendSubmit(LendSubmitRequest request);

    LendTrialResponse lendTrial(LendTrialRequest request);
}
