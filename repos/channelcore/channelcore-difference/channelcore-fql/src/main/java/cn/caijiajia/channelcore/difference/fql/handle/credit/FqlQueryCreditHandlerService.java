package cn.caijiajia.channelcore.difference.fql.handle.credit;

import cn.caijiajia.channelcore.difference.fql.entity.webvo.credit.FqlQueryCreditRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.credit.FqlQueryCreditResponse;
import cn.caijiajia.channelcore.difference.fql.service.credit.FqlQueryCreditService;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 查询授信结果
 *
 * @author admin
 */
@RestFulHandler(name = "fqlQueryCredit", describe = "【接口】查询授信")
@Slf4j
public class FqlQueryCreditHandlerService extends AbsRestFulHandlerService<FqlQueryCreditRequest, FqlQueryCreditResponse> {

    @Autowired
    private FqlQueryCreditService fqlQueryCreditService;

    @Override
    public void verifyParameter(FqlQueryCreditRequest request) throws BizException {
    }

    @Override
    public FqlQueryCreditResponse handle(FqlQueryCreditRequest queryCreditRequest) throws ServiceException {
        return fqlQueryCreditService.handle(queryCreditRequest);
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
