package cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq;

import org.apache.commons.lang3.StringUtils;

import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.HellWordRabbitMqRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
/**
 * <strong>Demo消息处理器</strong>
 * 注意: spring 初始化加载 bean 名称是获取 routeKey , 测试完后注释掉‘@RabbitMqHandler’
 * @author shaowei.duan
 */
//@RabbitMqHandler(routeKey = "channelcore.queue.lendResult")
public class HellWordRabbitMqHandler extends AbsRabbitmqHandlerService<HellWordRabbitMqRequest , RabbitMqProcessResponse>{
	@Override
	public void verifyParameter(HellWordRabbitMqRequest request) throws BizException {
		HellWordRabbitMqRequest req = (HellWordRabbitMqRequest)request;
		if (StringUtils.isBlank(req.getName())) {
			logger.error("参数不合法.拒绝处理....");
			throw new BizException("参数不合法.拒绝处理....") ;
		}
	}

	@Override
	public RabbitMqProcessResponse handle(HellWordRabbitMqRequest request) throws ServiceException {
		HellWordRabbitMqRequest req = (HellWordRabbitMqRequest)request;
		logger.info("处理器已经执行 name:{}", req.getName());
		if (req.getName().equals("duansw")) {
			logger.info("处理器验证 处理失败任务插入Pipeline");
			throw new ServiceException("模拟异常发生.");
		} ;
		return (RabbitMqProcessResponse)convertToDto(null);
	}

	@Override
	public Object convertToDo(Request request) {
		return null;
	}

	@Override
	public Response convertToDto(Object value) {
		return  RabbitMqProcessResponse.builder().build();
	}
	
	@Override
	public void afterPropertiesSet() throws Exception {
		logger.info("###########HellWordRabbitMqHandler##########加载了....");
		super.afterPropertiesSet();
	}

}
