package cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.UserExceedRabbitMqRequest;
import cn.caijiajia.channelcore.enums.*;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.difference.BaseRestFulService;
import cn.caijiajia.channelcore.service.difference.RestFulServiceContext;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;
import cn.caijiajia.channelcore.service.difference.lend.ILendOrderService;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;

/**
 * 逾期推送处理器
 * @author wangtaotao
 */
@RabbitMqHandler(routeName = "default", routeKey = "channelcore.queue.userExceed", describe = "【消息】逾期消息")
public class UserExceedRabbitMqHandler extends AbsRabbitmqHandlerService<UserExceedRabbitMqRequest, RabbitMqProcessResponse> {

    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private RestFulServiceContext restFulServiceContext;

    @Override
    public void verifyParameter(UserExceedRabbitMqRequest request) throws BizException {
        UserInfo userInfo = userService.queryByUid(request.getUid());
        if (userInfo == null) {
            logger.warn("非api渠道用户，拒绝处理....");
            throw new BizException("非api渠道用户，拒绝处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(UserExceedRabbitMqRequest request) {
        logger.info("接收逾期消息:{}", JSON.toJSON(request));
        List<LendOrder> orders = lendBasicService.queryLendingOrdersByUid(request.getUid());
        //推送还款计划
        for (LendOrder lendorder : orders) {
            String channel = lendorder.getChannel();
            //如果订单还在贷中，推送还款计划
            if (lendorder.getLoanStatus().equals(LendOrderStatusEnum.LEND_SUCCESS.name()) && SystemChannel.allChannels().contains(channel)) {
                //推送还款计划
                final BaseRestFulService baseRestFulService = restFulServiceContext.fetchRestFulService(channel, RestFulServices.LEND_ORDER_NOTIFY.getServiceId());
                if (baseRestFulService != null) {
                    ILendOrderService lendOrderService = (ILendOrderService) baseRestFulService;
                    lendOrderService.notifyExceed(lendorder);
                } else {
                    logger.info("channel {} not find lendOrderService", channel);
                }
            }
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
