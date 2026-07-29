package cn.caijiajia.channelcore.openapi.handle.lxj;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import lombok.extern.slf4j.Slf4j;

/**
 * 乐享借获取借款下一步增验信息
 * @author xiayu
 */
@RestFulHandler(name = "lxjdrawStepQuery", describe = "【接口】 乐享借获取借款下一步增验信息")
@Slf4j
public class LXJDrawStepQueryHandler extends AbsRestFulHandlerService<LendQueryRequest, DefaultResponseBody> {


    /**
     * 根据业务需求，对传入的请求参数进行验证。
     * 此方法旨在对接收到的creditApplyRequest请求进行验证，确保请求参数的合法性和完整性。
     * 如果参数不合法，应抛出BizException异常，以提示调用方进行相应的处理。
     *
     * @param lendQueryRequest 需要验证的请求参数对象，包含具体的查询条件。
     * @throws BizException 如果参数验证失败，抛出此业务异常。
     */
    @Override
    public void verifyParameter(LendQueryRequest lendQueryRequest) throws BizException {

    }

    /**
     * 授信信息推送
     *
     * @param creditApplyRequest
     * @return DefaultResponseBody 返回结果
     * @throws ServiceException 如果处理过程中出现服务异常。
     */
    @Override
    public DefaultResponseBody handle(LendQueryRequest creditApplyRequest) throws ServiceException {

        return DefaultResponseBody.success();
    }


    /**
     * 请求转换
     *
     * @param request 请求
     * @return 装换后对象
     */
    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    /**
     * 响应转换
     *
     * @param o 响应
     * @return 装换后对象
     */
    @Override
    public Response convertToDto(Object o) {
        return null;
    }

}
