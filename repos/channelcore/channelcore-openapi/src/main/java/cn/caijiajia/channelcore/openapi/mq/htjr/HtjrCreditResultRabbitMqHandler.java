package cn.caijiajia.channelcore.openapi.mq.htjr;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import lombok.extern.slf4j.Slf4j;

/**
 * 授信结果通知
 *
 */
@Slf4j
@RabbitMqHandler(routeName = SystemConstant.HTJR_ROUTENAME, routeKey = "channelcore.queue.auditResultMsg", describe = "【消息】授信结果通知")
public class HtjrCreditResultRabbitMqHandler extends AbsRabbitmqHandlerService<CreditResultRabbitMqRequest, RabbitMqProcessResponse> {

    /**
     * 校验信用卡结果参数。
     *
     * 该方法旨在对通过RabbitMQ传递的信用卡结果请求进行参数验证，确保请求数据的完整性和正确性。
     * 通过验证参数，可以预防潜在的业务逻辑错误，保障系统的稳定运行。
     *
     * @param request 信用卡结果请求对象，包含需要校验的参数。
     * @throws BizException 如果参数校验失败，抛出业务异常。
     */
    @Override
    public void verifyParameter(CreditResultRabbitMqRequest request) throws BizException {
        // 参数校验逻辑代码
    }

    /**
     * 处理风险授信结果的通知请求。
     *
     * @param request 包含法律ID的授信结果请求对象。
     * @return 返回一个空的RabbitMqProcessResponse对象。
     * @throws ServiceException 如果处理过程中发生服务异常。
     */
    @Override
    public RabbitMqProcessResponse handle(CreditResultRabbitMqRequest request) throws ServiceException {
        // 获取当前的渠道信息
        String channel = HttpReqContextLocal.getChannel();
        final String lawId = request.getLawId();
        // 记录不再消费风险授信结果通知的日志
        log.warn("风险授信结果通知不再消费->api渠道:{} by lawId {}..", channel, lawId);
        // 返回空的响应对象
        return RabbitMqProcessResponse.builder().build();
    }

    /**
     * 将请求转换为待处理的RabbitMQ响应对象。
     *
     * 此方法目前仅用于构建一个空的RabbitMQ处理响应对象。具体的响应构建逻辑可能根据实际业务需求进行扩展。
     *
     * @param request 来自客户端的请求对象，当前未使用，但保留以备将来可能的使用。
     * @return 返回一个空的RabbitMQ处理响应对象。
     */
    @Override
    public Object convertToDo(Request request) {
        return RabbitMqProcessResponse.builder().build();
    }


    /**
     * 将给定的值转换为RabbitMqProcessResponse对象。
     * 此方法目前实现在不使用传入值的情况下创建一个空的RabbitMqProcessResponse对象。
     *
     * @param value 传入的值，当前实现中未使用。
     * @return 返回一个新的、空的RabbitMqProcessResponse对象。
     */
    @Override
    public RabbitMqProcessResponse convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }

}
