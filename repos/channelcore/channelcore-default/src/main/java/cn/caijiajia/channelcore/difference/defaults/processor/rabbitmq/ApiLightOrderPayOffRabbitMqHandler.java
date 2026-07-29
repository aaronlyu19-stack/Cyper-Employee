package cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.FundOrderPayOffRabbitMqRequest;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.difference.BaseRestFulService;
import cn.caijiajia.channelcore.service.difference.RestFulServiceContext;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;
import cn.caijiajia.channelcore.service.difference.lend.ILendOrderService;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 轻资产结清消息处理器
 *
 * @author wangtaotao
 */
@RabbitMqHandler(routeName = "default", routeKey = "channelcore.queue.fundcore.light.orderPayOff", describe = "【消息】轻资产结清消息")
public class ApiLightOrderPayOffRabbitMqHandler extends AbsRabbitmqHandlerService<FundOrderPayOffRabbitMqRequest, RabbitMqProcessResponse> {

    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private RestFulServiceContext restFulServiceContext;

    @Override
    public void verifyParameter(FundOrderPayOffRabbitMqRequest request) throws BizException {
    }

    @Override
    public RabbitMqProcessResponse handle(FundOrderPayOffRabbitMqRequest request) {
        logger.info("接收轻资产结清消息:{}", JSON.toJSON(request));

        final String orderNo = request.getOrderNo();
        LendOrder lendOrder = lendOrderWrapMapper.queryByOrderNo(orderNo);
        if (lendOrder != null && !LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
            final String channel = lendOrder.getChannel();
            //推送还款计划
            final BaseRestFulService baseRestFulService = restFulServiceContext.fetchRestFulService(channel, RestFulServices.LEND_ORDER_NOTIFY.getServiceId());
            if (baseRestFulService != null) {
                ILendOrderService lendOrderService = (ILendOrderService) baseRestFulService;
                lendOrderService.notifyPayOff(lendOrder);
            } else {
                logger.info("channel {} not find lendOrderService", channel);
            }
            // 更新lendOrder
            lendBasicService.payOffByOrderNo(orderNo, new Date());
        }
        return RabbitMqProcessResponse.builder().build();
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }

}
