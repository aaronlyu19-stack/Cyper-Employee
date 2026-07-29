package cn.caijiajia.channelcore.difference.jingdong.handle;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongBatchDeductRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongBatchDeductResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;

@RestFulHandler(name = "jingdongBatchDeduct", describe = "【接口】京东批量代扣")
public class JingdongBatchDeductHandlerService extends AbsRestFulHandlerService<JingdongBatchDeductRequest, JingdongBatchDeductResponse> {

    @Override
    public void verifyParameter(JingdongBatchDeductRequest request) throws BizException {

    }

    @Override
    public JingdongBatchDeductResponse handle(JingdongBatchDeductRequest request) throws ServiceException {
        return JingdongBatchDeductResponse.builder().build();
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
