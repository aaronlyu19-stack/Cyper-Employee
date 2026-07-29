package cn.caijiajia.channelcore.difference.ppd.processor.rabbitmq;

import javax.annotation.Resource;

import org.springframework.beans.factory.annotation.Autowired;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableMap;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdNotifOutDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend.PPdLendResultPush;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.mqdto.RemittanceBackRabbitMqRequest;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendQueryService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
@RabbitMqHandler(routeName = PPdSystemConstant.RouteName_Code, routeKey = "channelcore.queue.remittanceBack", describe = "【消息】拍拍贷退汇结果通知")
public class PPdRemittanceBackRabbitMqHandler extends AbsRabbitmqHandlerService<RemittanceBackRabbitMqRequest, RabbitMqProcessResponse> {

	   @Resource
	    private IUserService userService;
	    @Resource
	    private ILendBasicService lendBasicService;
	    @Resource
	    private CommonService commonService;
	    @Resource
	    private ICardBasicService cardBasicService;
	    @Resource
	    private ILendQueryService lendQueryService;
	    @Resource
	    private ConfigsUtil configsUtil;
	    @Resource
	    private ICreditQueryService creditQueryService;
	    @Autowired
	    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
	    
	    @Override
	    public void verifyParameter(RemittanceBackRabbitMqRequest request) throws BizException {
	        UserInfo userInfo = userService.queryByUid(request.getUid());
	        if (userInfo == null) {
	            logger.warn("非api渠道用户，拒绝处理....");
	            throw new BizException("非api渠道用户，拒绝处理....");
	        }
	    }

	    @Override
	    public RabbitMqProcessResponse handle(RemittanceBackRabbitMqRequest request) {
	    	String reqStr = JSON.toJSONString(request) ;
	        logger.info("接收拍拍贷退汇结果消息 :{} ", reqStr);
	        String channel = request.getChannel();
	        //判断是不是channelcore授信通过用户，如果是推送额度变更通知
	        UserApply ua = creditQueryService.getUserApplyPass(request.getUid(), channel);
	        if (null == ua) {
	        	logger.info("拍拍贷借款成功推送额度变更授信成功记录不存在.uid:{}", request.getUid());
	            return RabbitMqProcessResponse.builder().build();
	        }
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
	        //调用公共借款结果处理逻辑
	        LendOrder lendOrder = lendBasicService.dealLendResult(lendResultreq);
	        if (lendOrder == null) {
	        	logger.warn("退汇更新失败.");
	        	throw new ServiceException("退汇更新失败");
	        }
	        PPdLendResultPush ppdLendResultPush = PPdLendResultPush.builder()
	                .orderNo(ua.getSerial())
	                .loanNo(lendOrder.getSerial())
	                .assetType(1)
	                .orderStatus(convertOrderStatus(LendOrderStatusEnum.valueOf(lendOrder.getLoanStatus())))
	                .loanAmount(lendOrder.getAmount())
	                .loanPeriod(lendOrder.getStage())
	                .updateTime(lendOrder.getUpdatedAt().getTime()/1000)
	                .reason(lendResultreq.getFailedReason())
	                .canApplyTime(System.currentTimeMillis()/1000)
	                .build();

	        if (lendResultreq.getLendStatus() == LendStatusCode.lent) {
	            //放款成功且是本渠道授信通过用户推送额度
	            ppdLendResultPush.setLoanTime(lendOrder.getUpdatedAt().getTime()/1000);
	            ppdLendResultPush.setAssetStatus(ImmutableMap.of("type",1,"status",1));
	        }else if(lendResultreq.getLendStatus() == LendStatusCode.rejected || lendResultreq.getLendStatus() == LendStatusCode.lendFailed){
	            ppdLendResultPush.setAssetStatus(ImmutableMap.of("type",1,"status",-1));
	        }
	        //推送借款结果
	        PPdNotifOutDTO outDto =commonService.egressPost(lendOrder.getChannel(), "lendResultNotify", ppdLendResultPush, PPdNotifOutDTO.class);
	        if (outDto.getCode() != 200) {
	        	logger.info("返回结果非成功! code:{}", outDto.getCode());
	            throw new ServiceException(new RuntimeException(outDto.getMsg()));
	        }
	        return convertToDto(null);
	    }
	    private int convertOrderStatus(LendOrderStatusEnum lendOrderStatus) {
	        switch (lendOrderStatus) {
	            case CREATED:
	            case PROCESSING:
	                return 160;
	            case SUBMIT_FAIL:
	            case LEND_FAIL:
	                return 169;
	            case LEND_SUCCESS:
	                return 170;
	            case PAY_OFF:
	                return 200;
	            default:
	                return 90;
	        }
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
