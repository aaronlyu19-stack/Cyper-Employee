package cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayNoticeService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;

@RabbitMqHandler(routeKey = "channelcore.queue.repayengine.repayResult",describe = "【消息】新入账消息转发通知")
public class RepayengineRepayResultRouteRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {
	@Autowired
	private ChannelcoreProductImpl channelcoreProductImpl;
	@Resource
	private ILendBasicService lendBasicService;
	@Autowired
	private LendOrderWrapMapper lendOrderWrapMapper;
	@Resource
	private IRepayPlanService repayPlanService;
	@Autowired
	private IRepayNoticeService repayNoticeService;
	
	@Override
	public void verifyParameter(RepayApplyResultMsg request) throws BizException {
		repayNoticeService.rebackNotice(request);
		if(CollectionUtils.isEmpty(request.getRepayDetailList())){
			logger.warn("不存在还款入账明细列表，无需处理....");
			throw new BizException("不存在还款入账明细列表，无需处理....");
		}
	}

	@Override
	public RabbitMqProcessResponse handle(RepayApplyResultMsg request) throws ServiceException {
		logger.info("接收入账结果消息:{}", JSONObject.toJSON(request));
		/////// 遍历 orderNo 对应 channel
		List<String> orderNos =request.getStageOrderNoList();
		for (String orderNo:orderNos) {
			//由于存在重复授信的记录，根据orderNo查询授信通过记录确定渠道
			LendOrder lendOrder = lendOrderWrapMapper.queryByOrderNo(orderNo);
			if (lendOrder != null) {
				logger.info("分发入账消息的订单：{}", JSON.toJSON(lendOrder));
				channelcoreProductImpl.sendRouterEventExceedMsg(lendOrder.getChannel(), "channelcore.queue.order.repayResult", request);

				OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(orderNo).build());
				if (orderInfoResp != null) {
					//结清更新为结清状态
					if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())) {
						lendBasicService.payOffByOrderNo(orderNo, request.getFinishedTime());
					}
				}
			}
		}
		return RabbitMqProcessResponse.builder().build();
	}
	@Override
	public Object convertToDo(Request request) {
		return null;
	} ;
	@Override
	public Response convertToDto(Object value) {
		return RabbitMqProcessResponse.builder().build();
	} ;

}
