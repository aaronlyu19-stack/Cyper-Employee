package cn.caijiajia.channelcoreapi.api.handler.lend;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendResultQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendResultQueryResp;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.service.lend.LendSubmitService;

/**
 * 融担借款风险审核结果查询
 *
 * @author shaowei.duan
 * 
 */
@Service
public class LendGuaranteeResultQueryApiHandlerImpl implements IApiHandler<LendResultQueryReq, LendResultQueryResp> {

    @Autowired
    private LendSubmitService lendSubmitService;

    @Override
    public String method() {
        return Method.LEND_GUARANTEE_RESULT_QUERY.getMethod();
    }

    @Override
    public LendResultQueryResp handle(LendResultQueryReq lendResultQueryReq) {
        return lendSubmitService.queryLendResult(lendResultQueryReq.setQuerLocalLendRecord(true));
    }

    @Override
    public Class<LendResultQueryReq> requestClass() {
        return LendResultQueryReq.class;
    }
}
