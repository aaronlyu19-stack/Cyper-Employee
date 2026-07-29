package cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq;

import javax.annotation.Resource;

import org.springframework.beans.factory.annotation.Autowired;

import com.alibaba.fastjson.JSON;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.mqdto.RemittanceBackRabbitMqRequest;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;

@RabbitMqHandler(routeKey = "channelcore.queue.remittanceBack",describe = "【消息】退汇结果通知")
public class RemittanceBackRabbitMqHandler extends AbsRabbitmqHandlerService<RemittanceBackRabbitMqRequest, RabbitMqProcessResponse>{
    @Resource
    private IUserService userService;
    @Autowired
    private LendBasicServiceImpl lendBasicService;
    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    
	@Override
	public void verifyParameter(RemittanceBackRabbitMqRequest request) {
        UserInfo userInfo = userService.queryByUid(request.getUid());
        if (userInfo == null) {
            logger.warn("非api渠道用户，拒绝处理....");
            throw new BizException("非api渠道用户，拒绝处理....");
        }
	}

	@Override
	public RabbitMqProcessResponse handle(RemittanceBackRabbitMqRequest request)  {
		String reqStr = JSON.toJSONString(request) ;
		logger.info("接收退汇消息:{}", reqStr);
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByOrderNo(request.getOrderNo());
        if (lendOrderExt == null) {
        	logger.warn("OrderNo不存在 {}",request.getOrderNo());
        	return convertToDto(null);
        }
        if (!LendOrderExtStatusEnum.SUCCESS.name().equals(lendOrderExt.getStatus())) {
        	logger.warn("只有借款成功才能退汇");
        	return convertToDto(null);
        }
		LendResultRabbitMqRequest lendResultreq = new LendResultRabbitMqRequest();
		lendResultreq.setUid(request.getUid());
		lendResultreq.setOrderNo(request.getOrderNo());
		lendResultreq.setLendStatus(LendStatusCode.lendFailed);
		lendResultreq.setFailedReason("人工发起退汇");
		LendOrder lendOrder = lendBasicService.dealLendResult(lendResultreq);
        if (lendOrder == null) {
        	logger.warn("退汇更新失败.");
        	throw new ServiceException("退汇更新失败");
        }
		return convertToDto(null);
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
