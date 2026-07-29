package cn.caijiajia.channelcore.openapi.handle.dxm;

import cn.caijiajia.channelcore.difference.defaults.handle.equity.GetEquityUseUrlHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.EquityUserUrlQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.EquityUserUrlQueryResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmQueryPrimeTokenRequest;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmQueryPrimeTokenResponse;

import javax.annotation.Resource;

/**
 * @author lianting
 * @date 2025/0715 16:50
 */
@RestFulHandler(name = "dxmQueryPrimeToken", describe = "【接口】度小满权益获取行权token")
public class DxmQueryPrimeTokenHandler extends AbsRestFulHandlerService<DxmQueryPrimeTokenRequest, DxmQueryPrimeTokenResponse> {

    @Resource
    private GetEquityUseUrlHandlerService getEquityUseUrlHandlerService;


    @Override
    public void verifyParameter(DxmQueryPrimeTokenRequest request) throws BizException {
        EquityUserUrlQueryRequest equityUserUrlQueryRequest = new EquityUserUrlQueryRequest(request.getInstPrimeOrderId(),null);
        getEquityUseUrlHandlerService.verifyParameter(equityUserUrlQueryRequest);
    }

    @Override
    public DxmQueryPrimeTokenResponse handle(DxmQueryPrimeTokenRequest request) throws ServiceException {
        EquityUserUrlQueryRequest equityUserUrlQueryRequest = new EquityUserUrlQueryRequest(request.getInstPrimeOrderId(),null);
        EquityUserUrlQueryResponse equityUserUrlQueryResponse = getEquityUseUrlHandlerService.handle(equityUserUrlQueryRequest);
        return new DxmQueryPrimeTokenResponse(equityUserUrlQueryResponse.getEquityUserUrl());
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
