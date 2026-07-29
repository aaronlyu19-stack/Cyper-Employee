package cn.caijiajia.channelcoreapi.api.handler.repay;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayQueryResp;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQueryResultBO;
import cn.caijiajia.channelcoreapi.service.repay.RepayResultService;
import cn.caijiajia.channelcoreapi.util.RespUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 还款结果查询
 *
 * @author: wuqingwu
 * @create: 2025/02/18 14:41
 */
@Service
public class RepayResultQueryApiHandlerImpl implements IApiHandler<RepayQueryReq, RepayQueryResp> {

    @Autowired
    private RepayResultService repayResultService;

    @Override
    public String method() {
        return Method.REPAY_RESULT.getMethod();
    }

    @Override
    public RepayQueryResp handle(RepayQueryReq repayQueryReq) {
        RepayQueryResultBO repayQueryResultBO = repayResultService.repayResultQuery(repayQueryReq.getChannel(), repayQueryReq.getChannelRepaySerial());
        if(repayQueryResultBO == null){
            return RespUtil.createResp(ResponseEnum.REPAY_RECORD_NOT_EXIST, new RepayQueryResp());
        }
        return RespUtil.createSuccessResp(RepayMapping.INSTANCE.convertRepayQueryResp(repayQueryResultBO,repayQueryReq.getChannelRepaySerial()));
    }

    @Override
    public Class<RepayQueryReq> requestClass() {
        return RepayQueryReq.class;
    }
}
