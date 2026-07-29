package cn.caijiajia.channelcore.openapi.handle.dxm;

import cn.caijiajia.channelcore.difference.defaults.handle.equity.EquityInfoQueryHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.EquityInfoQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.EquityInfoQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmPrimeApplyRequest;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmPrimeApplyResponse;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author lianting
 * @date 2025/07/15 16:50
 */
@RestFulHandler(name = "dxmPrimeOrderApply", describe = "【接口】度小满权益下单")
public class DxmPrimeOrderApplyHandler extends AbsRestFulHandlerService<DxmPrimeApplyRequest, DxmPrimeApplyResponse> {
    @Autowired
    private EquityInfoQueryHandlerService equityInfoQueryHandlerService;

    @Override
    public void verifyParameter(DxmPrimeApplyRequest request) throws BizException {

    }

    @Override
    public DxmPrimeApplyResponse handle(DxmPrimeApplyRequest request) throws ServiceException {

        DxmPrimeApplyResponse response = new DxmPrimeApplyResponse();
        //再查询权益包信息给amount赋值
        response.setAmount(request.getTrialAmount());
        //默认返回度小满订单号
        response.setInstPrimeOrderId(request.getPrimeOrderId());
        return response;
    }

    /**
     * 获取LendSubmitRequest
     * @param request   度小满权益下单请求
     * @return  权益下单请求
     */
    private LendSubmitRequest getLendSubmitRequest(DxmPrimeApplyRequest request) {
        LendSubmitRequest lendSubmitRequest = new LendSubmitRequest();
        lendSubmitRequest.setUserId(request.getUserId());
        lendSubmitRequest.setChooseEquityLend(Indicator.Y);
        lendSubmitRequest.setChannelEquityOrderNo(request.getPrimeOrderId());
        lendSubmitRequest.setLendToken(request.getPrimePackageId());
        return lendSubmitRequest;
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
