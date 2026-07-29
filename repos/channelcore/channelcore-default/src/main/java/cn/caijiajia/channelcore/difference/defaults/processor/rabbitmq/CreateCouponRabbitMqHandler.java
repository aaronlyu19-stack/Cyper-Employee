package cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.CreateCouponRabbitMqRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.difference.BaseRestFulService;
import cn.caijiajia.channelcore.service.difference.RestFulServiceContext;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;
import cn.caijiajia.channelcore.service.difference.lend.ICreateCouponService;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <pre>
 * API渠道发放优惠券消息处理器
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/2/22
 */
@RabbitMqHandler(routeName = "default", routeKey = "channelcore.queue.createCoupon", describe = "【消息】API渠道发放优惠券")
public class CreateCouponRabbitMqHandler extends AbsRabbitmqHandlerService<CreateCouponRabbitMqRequest, RabbitMqProcessResponse> {
    @Resource
    private IUserService userService;
    @Autowired
    private RestFulServiceContext restFulServiceContext;

    @Override
    public void verifyParameter(CreateCouponRabbitMqRequest request) throws BizException {
        if (StringUtils.isAnyBlank(request.getCouponId(), request.getApplyToApp(), request.getUid(), request.getType())) {
            logger.warn("发券参数异常，拒绝处理....");
            throw new BizException("发券参数异常，拒绝处理....");
        }
        if (!JSONUtil.isJsonArray(request.getApplyToApp())) {
            logger.warn("发券applyToApp参数异常，拒绝处理....");
            throw new BizException("发券applyToApp参数异常，拒绝处理....");
        }
        UserInfo userInfo = userService.queryByUid(request.getUid());
        if (userInfo == null) {
            logger.warn("非api渠道用户，拒绝处理....");
            throw new BizException("非api渠道用户，拒绝处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(CreateCouponRabbitMqRequest request) throws ServiceException {
        logger.info("接收API渠道发放优惠券:{}", JSON.toJSON(request));
        final String applyToApp = request.getApplyToApp();
        final List<String> supportChannels = JSONUtil.parseArray(applyToApp).stream()
                .map(Objects::toString).map(String::toUpperCase)
                .distinct().collect(Collectors.toList());
        List<UserInfo> userInfoList = userService.queryListByUid(request.getUid());
        userInfoList.stream()
                .filter(userInfo -> supportChannels.contains(userInfo.getChannel()))
                .forEach(e -> {
                    String channel = e.getChannel();
                    final BaseRestFulService baseRestFulService = restFulServiceContext.fetchRestFulService(channel, RestFulServices.CREATE_COUPON.getServiceId());
                    if (baseRestFulService != null) {
                        ICreateCouponService createCouponService = (ICreateCouponService) baseRestFulService;
                        createCouponService.createCouponNotify(request);
                    }
                });
        return RabbitMqProcessResponse.builder().build();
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
