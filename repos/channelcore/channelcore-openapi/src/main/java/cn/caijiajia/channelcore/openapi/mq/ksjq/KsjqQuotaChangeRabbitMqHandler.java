package cn.caijiajia.channelcore.openapi.mq.ksjq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.openapi.mq.ksqb.KsqbQuotaChangeRabbitMqHandler;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 快手钱包调额调价消息
 *
 */
@RabbitMqHandler(routeName = SystemConstant.KSJQ_ROUTENAME, routeKey = "channelcore.queue.availableQuota.change", describe = "【消息】快手钱包调额消息")
public class KsjqQuotaChangeRabbitMqHandler extends AbsRabbitmqHandlerService<AvailableQuotaChangeRabbitMqRequest, RabbitMqProcessResponse> {

    @Autowired
    private KsqbQuotaChangeRabbitMqHandler handler;

    @Override
    public void verifyParameter(AvailableQuotaChangeRabbitMqRequest availableQuotaChangeRabbitMqRequest) throws BizException {

    }

    @Override
    public RabbitMqProcessResponse handle(AvailableQuotaChangeRabbitMqRequest availableQuotaChangeRabbitMqRequest) throws ServiceException {
        return handler.handle(availableQuotaChangeRabbitMqRequest);
    }

    @Override
    public Object convertToDo(Request request) {
        return RabbitMqProcessResponse.builder().build();
    }

    @Override
    public Response convertToDto(Object o) {
        return RabbitMqProcessResponse.builder().build();
    }
}
