package cn.caijiajia.channelcore.difference.zhx.processor.rabbitmq;

import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;

@RabbitMqHandler(routeName = ZhxSystemConstant.ROUTENAME_CODE_VIVO
                                     , routeKey = "channelcore.queue.auditResultMsg", describe = "【消息】融担授信结果通知")
public class ZhxCreditResultRabbitMqHandler extends AbsRabbitmqHandlerService<CreditResultRabbitMqRequest, RabbitMqProcessResponse> {

    @Override
    public void verifyParameter(CreditResultRabbitMqRequest request) throws BizException {
    }

    @Override
    public RabbitMqProcessResponse handle(CreditResultRabbitMqRequest request) throws ServiceException {
        String channel = HttpReqContextLocal.getChannel();
        final String lawId = request.getLawId();
        logger.warn("风险授信结果通知不再消费->api渠道:{} by lawId {}..", channel, lawId);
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
