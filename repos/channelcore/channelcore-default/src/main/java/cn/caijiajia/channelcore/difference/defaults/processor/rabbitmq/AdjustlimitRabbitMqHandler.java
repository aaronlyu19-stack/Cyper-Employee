package cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RabbitTriggerWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.AdjustlimitRabbitMqRequest;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@RabbitMqHandler(routeKey = "channelcore.queue.adjustlimitResult",describe = "【消息】调额结果通知")
public class AdjustlimitRabbitMqHandler extends AbsRabbitmqHandlerService<AdjustlimitRabbitMqRequest, RabbitMqProcessResponse> {
	@Autowired
	private ChannelcoreProductImpl channelcoreProductImpl;
	@Autowired
	private RabbitTriggerWrapMapper rabbitTriggerWrapMapper;
	
	@Override
	public void verifyParameter(AdjustlimitRabbitMqRequest request) throws BizException {
		if (StringUtils.isNotBlank(request.getStatus()) && !"SUCCESS".equals(request.getStatus())) {
			logger.info("状态不正常 status:{} , 流程完结且成功",request.getStatus());
			throw new BizException("非法的状态,Status:"+request.getStatus());
		}
	}

	@Override
	public RabbitMqProcessResponse handle(AdjustlimitRabbitMqRequest request) throws ServiceException {
		logger.info("接收调额结果消息:{}", JSONObject.toJSON(request));
		List<UserInfo> list = rabbitTriggerWrapMapper.findByUid(request.getUid());
		if (null == list || list.isEmpty()) {
			logger.info("非法的uid:{} 参数",request.getUid());
			throw new BizException("非法的参数,不存在的uid:"+request.getUid());
		} ;
		for (UserInfo userInfo : list) {
			AvailableQuotaChangeRabbitMqRequest req = new AvailableQuotaChangeRabbitMqRequest();
			req.setChannel(userInfo.getChannel());
			req.setOtherAffiliate(request);
			req.setUid(userInfo.getUid());
			channelcoreProductImpl.sendRouterEventExceedMsg(userInfo.getChannel(), "channelcore.queue.availableQuota.change", req);
		} ;
		return RabbitMqProcessResponse.builder().build();
	} ;
	@Override
	public Object convertToDo(Request request) {
		return null;
	} ;
	@Override
	public Response convertToDto(Object value) {
		return RabbitMqProcessResponse.builder().build();
	} ;

}
