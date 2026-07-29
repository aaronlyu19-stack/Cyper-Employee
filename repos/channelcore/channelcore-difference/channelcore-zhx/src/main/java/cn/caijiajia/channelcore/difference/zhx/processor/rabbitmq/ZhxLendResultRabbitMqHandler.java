package cn.caijiajia.channelcore.difference.zhx.processor.rabbitmq;

import javax.annotation.Resource;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.consts.BizFact;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import com.alibaba.fastjson.JSON;
import com.xiaoleilu.hutool.util.StrUtil;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;

import java.util.Map;

@RabbitMqHandler(routeName = ZhxSystemConstant.ROUTENAME_CODE_VIVO, 
          routeKey = "channelcore.queue.lendResult", describe = "【消息】融担借款结果消息")
public class ZhxLendResultRabbitMqHandler extends 
               AbsRabbitmqHandlerService<LendResultRabbitMqRequest, RabbitMqProcessResponse>{

	@Autowired
	private ICreditQueryService creditQueryServiceImpl;
	//
	private static final String CONTEXT_USERAPPLY_OBJ = "context_userApply_object";

	@Autowired
	private BizFlowExeService bizFlowExeService;

	@Resource
	private LendOrderExtWrapMapper lendOrderExtWrapMapper;
	
	@Override
	public void verifyParameter(LendResultRabbitMqRequest request) throws BizException {
		String channel = HttpReqContextLocal.getChannel();
		LendStatusCode lendStatusCode = request.getLendStatus() ;
        if ( ! (null != lendStatusCode && (LendStatusCode.rejected == lendStatusCode || LendStatusCode.lendFailed == lendStatusCode
        		|| LendStatusCode.lent == lendStatusCode) )) {
        	logger.warn("警告! 消息非终态,忽略消息 .");
        	logger.info(StrUtil.format("消息体:{}", JSON.toJSONString(request)));
        	throw new BizException(new RuntimeException("消息非终态,忽略消息"));
        } ;
		UserApply userApply = creditQueryServiceImpl.getUserApply(request.getUid(), channel);
        if (null == userApply) {
        	logger.warn(">>>无效的uid,拒绝处理! uid:{}",request.getUid());
            throw new BizException(new RuntimeException("无效的uid,拒绝处理!"));
        }
        HttpReqContextLocal.get().refreshArgument(CONTEXT_USERAPPLY_OBJ, userApply);
	}

	@Override
	public RabbitMqProcessResponse handle(LendResultRabbitMqRequest request) throws ServiceException {
		logger.info("zhx借款结果消息:  {}", JSON.toJSON(request));
		LendOrderExt lendOrderExt;
		if (StringUtils.isNotBlank(request.getInnerSerial())) {
			//借款异步提交失败超过最大次数根据innerSerial获取记录
			lendOrderExt = lendOrderExtWrapMapper.queryExtByInnerSerial(request.getInnerSerial());
		} else {
			lendOrderExt = lendOrderExtWrapMapper.queryExtByOrderNo(request.getOrderNo());
		}
		//如果返回的firstOrderNo和orderNo不一样，那么发生了订单重建，需要更新translog的orderNo和firstOrderNo
		if (lendOrderExt == null && !request.getOrderNo().equals(request.getFirstOrderNo())) {
			//根据第一次生成的订单号获取订单扩展信息
			lendOrderExt = lendOrderExtWrapMapper.queryExtByOrderNo(request.getFirstOrderNo());
		}
		if (null == lendOrderExt) {
			logger.warn("API用户:{}在还呗APP借款，订单号为：{}", request.getUid(), request.getOrderNo());
			return null;
		}

		Map<String, Object> facts = Maps.newHashMap();
		facts.put(BizFact.LEND_RESULT_RABBIT_MQ_REQUEST.getCode(), JSON.toJSONString(request));
		facts.put(BizFact.CHANNEL.getCode(), HttpReqContextLocal.getChannel());
		facts.put(BizFact.ASYN_HANDLE.getCode(), "Y");
		facts.put(BizFact.PROCESS_HANDLE_SOURCE.getCode(), "MQ");
		bizFlowExeService.callBackBizFlow(lendOrderExt.getInnerSerial(), facts);
		return RabbitMqProcessResponse.builder().build();

	}

	@Override
	public Object convertToDo(Request var1) {
		return null;
	}

	@Override
	public RabbitMqProcessResponse convertToDto(Object var1) {
		return RabbitMqProcessResponse.builder().build();
	}

}
