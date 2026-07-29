package cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.BlockCodeRabbitMqRequest;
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
import cn.caijiajia.channelcore.service.difference.lend.IBlockCodeService;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/2/6 10:50
 */
@RabbitMqHandler(routeName = "default", routeKey = "channelcore.queue.blockCode", describe = "【消息】管制码消息")
public class BlockCodeRabbitMqHandler extends AbsRabbitmqHandlerService<BlockCodeRabbitMqRequest, RabbitMqProcessResponse> {
    @Resource
    private IUserService userService;
    @Autowired
    private RestFulServiceContext restFulServiceContext;

    @Override
    public void verifyParameter(BlockCodeRabbitMqRequest request) throws BizException {
        UserInfo userInfo = userService.queryByUid(request.getUid());
        if (userInfo == null) {
            logger.warn("非api渠道用户，拒绝处理....");
            throw new BizException("非api渠道用户，拒绝处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(BlockCodeRabbitMqRequest request) throws ServiceException {
        logger.info("接收管制码消息:{}", JSON.toJSON(request));
        List<UserInfo> userInfoList = userService.queryListByUid(request.getUid());
        List<String> channelMissingUidList = new ArrayList<>();
        for (UserInfo userInfo : userInfoList) {
            String channel = userInfo.getChannel();
            if (StringUtils.isBlank(channel)) {
                channelMissingUidList.add(userInfo.getUid());
                continue;
            }
            final BaseRestFulService baseRestFulService = restFulServiceContext.fetchRestFulService(channel, RestFulServices.BLOCK_CODE.getServiceId());
            if (baseRestFulService != null) {
                IBlockCodeService blockCodeService = (IBlockCodeService) baseRestFulService;
                blockCodeService.blockCodeNotify(request);
            }
        }
        if (CollectionUtils.isNotEmpty(channelMissingUidList)) {
            logger.warn("用户无渠道信息，请检查渠道信息是否正确，uid:{}", channelMissingUidList);
        }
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
