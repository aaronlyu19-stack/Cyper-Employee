package cn.caijiajia.channelcore.difference.defaults.handle.card;

import cn.caijiajia.channelcore.entity.webvo.defaults.card.DefaultCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.DefaultCardResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;

/**
 * @author xun.wang
 * @description BindCardHandlerService
 * @date 2020/7/17 11:21 上午
 */
@RestFulHandler(name = "defaultCard", describe = "【接口】默认卡接口")
public class DefaultCardHandlerService extends AbsRestFulHandlerService<DefaultCardRequest, DefaultCardResponse> {
    @Override
    public void verifyParameter(DefaultCardRequest defaultCardRequest) throws BizException {

    }

    @Override
    public DefaultCardResponse handle(DefaultCardRequest defaultCardRequest) throws ServiceException {
        return null;
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object o) {
        return null;
    }
}
