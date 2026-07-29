package cn.caijiajia.channelcore.difference.defaults.handle.contract;

import cn.caijiajia.channelcore.entity.webvo.defaults.SignUrlRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SignUrlResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.contract.ISignService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * @author by XYQ
 * @Classname SignUrlHandlerService
 * @Description 在线签章协议处理类
 * @Date 20211013
 */
@RestFulHandler(name = "signUrl", describe = "【接口】在线签章协议地址服务")
@Slf4j
public class SignUrlHandlerService extends AbsRestFulHandlerService<SignUrlRequest,SignUrlResponse> {
    @Autowired
    private ISignService signService;

    @Override
    public void verifyParameter(SignUrlRequest request) throws BizException {

    }

    @Override
    public SignUrlResponse handle(SignUrlRequest request) throws ServiceException {
        String channel = HttpReqContextLocal.getChannel();
        String orderNo=request.getInOrderNo();
        return SignUrlResponse.builder()
                .list(signService.getSignInfos(channel,orderNo))
                .build();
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
