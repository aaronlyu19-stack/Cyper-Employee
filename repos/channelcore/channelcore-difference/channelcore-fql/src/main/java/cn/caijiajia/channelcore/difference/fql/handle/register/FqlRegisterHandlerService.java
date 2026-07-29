package cn.caijiajia.channelcore.difference.fql.handle.register;

import cn.caijiajia.channelcore.difference.fql.entity.webvo.register.FqlRegisterResponse;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import lombok.extern.slf4j.Slf4j;

/**
 * @description: 注册，只是为了提供接口，返回成功即可（分期乐流程需要）
 * @author: xiajiyun
 * @createDate: 2023-04-06 8:00 下午
 */
@Slf4j
@RestFulHandler(name = "register", describe = "【接口】注册")
public class FqlRegisterHandlerService extends AbsRestFulHandlerService<RestFulRequestBody, FqlRegisterResponse> {


    @Override
    public void verifyParameter(RestFulRequestBody restFulRequestBody) throws BizException {

    }

    @Override
    public FqlRegisterResponse handle(RestFulRequestBody restFulRequestBody) throws ServiceException {
        return FqlRegisterResponse.builder().registerState(1000).partnerUserType(1).build();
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
