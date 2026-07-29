package cn.caijiajia.channelcore.openapi.mq.ksqb;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import lombok.extern.slf4j.Slf4j;

/**
 * 快手钱包授信结果通知
 *
 */
@Slf4j
@RabbitMqHandler(routeName = SystemConstant.KSQB_ROUTENAME, routeKey = "channelcore.queue.auditResultMsg", describe = "【消息】快手钱包授信结果通知")
public class KsqbCreditResultRabbitMqHandler extends AbsRabbitmqHandlerService<CreditResultRabbitMqRequest, RabbitMqProcessResponse> {

    @Override
    public void verifyParameter(CreditResultRabbitMqRequest request) throws BizException {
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
        return handleByChannel(request,SystemConstant.KSQB_ROUTENAME);
    }

    /**
     * 处理渠道通知不被消费的情况
     * 当接收到特定渠道的风险授信结果通知时，此方法将处理不再消费该通知的逻辑
     * 主要用于记录日志信息，表明某个渠道的风险授信结果通知将不再被系统消费
     *
     * @param request  包含通知信息的请求对象，用于获取贷款ID等信息
     * @param channel  发送通知的渠道标识，用于记录日志
     * @return 返回一个空的RabbitMqProcessResponse对象，表示不进行进一步的处理
     */
    public RabbitMqProcessResponse handleByChannel(CreditResultRabbitMqRequest request,String channel){
        // 获取当前的渠道信息
        final String lawId = request.getLawId();
        // 记录不再消费风险授信结果通知的日志
        log.warn("风险授信结果通知不再消费->api渠道:{} by lawId {}..", channel, lawId);
        // 返回空的响应对象
        return RabbitMqProcessResponse.builder().build();
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public RabbitMqProcessResponse convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }


}
