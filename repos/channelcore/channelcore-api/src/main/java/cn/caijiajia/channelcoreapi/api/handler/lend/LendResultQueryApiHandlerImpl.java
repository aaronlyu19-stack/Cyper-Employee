package cn.caijiajia.channelcoreapi.api.handler.lend;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendResultQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendResultQueryResp;
import cn.caijiajia.channelcoreapi.service.lend.LendSubmitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.channelcoreapi.constants.Method.LEND_RESULT_QUERY;

/**
 * 借款结果查询
 *
 * @author liuchenglong
 * @date 2025-02-14 16:32
 */
@Service
public class LendResultQueryApiHandlerImpl implements IApiHandler<LendResultQueryReq, LendResultQueryResp> {

    @Autowired
    private LendSubmitService lendSubmitService;

    @Override
    public String method() {
        return LEND_RESULT_QUERY.getMethod();
    }

    @Override
    public LendResultQueryResp handle(LendResultQueryReq lendResultQueryReq) {
        return lendSubmitService.queryLendResult(lendResultQueryReq);
    }

    @Override
    public Class<LendResultQueryReq> requestClass() {
        return LendResultQueryReq.class;
    }
}
