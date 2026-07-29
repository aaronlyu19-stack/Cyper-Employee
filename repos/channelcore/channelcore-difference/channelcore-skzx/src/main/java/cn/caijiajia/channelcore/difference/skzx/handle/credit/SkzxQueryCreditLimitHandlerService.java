package cn.caijiajia.channelcore.difference.skzx.handle.credit;

import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxQueryCreditResponse;
import cn.caijiajia.channelcore.difference.skzx.service.credit.SkzxQueryCreditService;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * 360数科智信查询授信
 *
 * @author wangtaotao
 */
@RestFulHandler(name = "skzxQueryCreditLimit", describe = "【接口】查询授信")
public class SkzxQueryCreditLimitHandlerService extends AbsRestFulHandlerService<QueryCreditRequest, SkzxQueryCreditResponse> {

    @Autowired
    private SkzxQueryCreditService skzxQueryCreditService;

    @Override
    public void verifyParameter(QueryCreditRequest request) throws BizException {
    }

    @Override
    public SkzxQueryCreditResponse handle(QueryCreditRequest queryCreditRequest) throws ServiceException {
        return skzxQueryCreditService.handle(queryCreditRequest);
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
