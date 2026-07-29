package cn.caijiajia.channelcore.difference.fql.handle.credit;

import cn.caijiajia.channelcore.difference.fql.entity.webvo.credit.FqlQueryCreditRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.credit.FqlQueryCreditResponse;
import cn.caijiajia.channelcore.difference.fql.service.credit.FqlQueryCreditService;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import org.springframework.beans.factory.annotation.Autowired;

@RestFulHandler(name = "fqlCreditLimit", describe = "【接口】授信额度查询")
public class FqlCreditLimitHandlerService extends AbsRestFulHandlerService<FqlQueryCreditRequest, FqlQueryCreditResponse> {

    @Autowired
    private FqlQueryCreditService fqlQueryCreditService;

    @Override
    public void verifyParameter(FqlQueryCreditRequest request) {

    }

    @Override
    public FqlQueryCreditResponse handle(FqlQueryCreditRequest creditLimitRequest) {
        return fqlQueryCreditService.handle(creditLimitRequest);
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}
