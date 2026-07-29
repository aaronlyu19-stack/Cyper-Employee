package cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RabbitTriggerWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.AdjustlimitRabbitMqRequest;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.mqdto.RiskFeeAdjustSmsRabbitMqRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@RabbitMqHandler(routeKey = "channelcore.queue.riskFeeAdjustSms",describe = "【消息】调价结果通知")
public class RiskFeeAdjustSmsRabbitMqHandler extends AbsRabbitmqHandlerService<RiskFeeAdjustSmsRabbitMqRequest, RabbitMqProcessResponse> {
	@Autowired
	private ChannelcoreProductImpl channelcoreProductImpl;
	@Autowired
	private RabbitTriggerWrapMapper rabbitTriggerWrapMapper;
	
	@Override
	public void verifyParameter(RiskFeeAdjustSmsRabbitMqRequest request) throws BizException {
	}

	@Override
	public RabbitMqProcessResponse handle(RiskFeeAdjustSmsRabbitMqRequest request) throws ServiceException {
		String logJsonStr = JSON.toJSONString(request);
		logger.info("接收调价结果消息:{}", logJsonStr);
		List<UserInfo> list = rabbitTriggerWrapMapper.findByUid(request.getUid());
		if (null == list || list.isEmpty()) {
			logger.info("非法的uid:{} 参数",request.getUid());
			throw new BizException("非法的参数,不存在的uid:"+request.getUid());
		} ;
		for (UserInfo userInfo : list) {
			AdjustlimitRabbitMqRequest al = new AdjustlimitRabbitMqRequest();
			al.setUid(request.getUid());al.setAdjustmentType("4");
			al.setStatus("SUCCESS");
			AvailableQuotaChangeRabbitMqRequest req = new AvailableQuotaChangeRabbitMqRequest();
			req.setChannel(userInfo.getChannel());
			req.setOtherAffiliate(al);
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
