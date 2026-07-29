package cn.caijiajia.channelcore.difference.ppd.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.entity.mqdto.PPdActiveRepayNotifyBo;
import cn.caijiajia.channelcore.difference.ppd.service.PpdRepayNotifyService;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LoanAccrualRabbitMqRequest;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.enums.LimitChangeEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.List;

@RabbitMqHandler(routeName = PPdSystemConstant.RouteName_Code,routeKey = "channelcore.queue.repayResult", describe = "【消息】主动还款结果消息")
public class PPdRepayResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayResultRabbitMqRequest, RabbitMqProcessResponse> {
    @Resource
    private IUserService userService;
    @Resource
    private IRepayBasicService repayBasicService;
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private ChannelcoreProductImpl channelcoreProductImpl;
    @Autowired
    private PpdRepayNotifyService ppdRepayNotifyService;
    
    @Override
    public void verifyParameter(RepayResultRabbitMqRequest request) throws BizException {
        RepayResultRabbitMqRequest req = (RepayResultRabbitMqRequest) request;
        UserInfo userInfo = userService.queryByUid(req.getUid());
        if (userInfo == null) {
            logger.warn("非api渠道用户，拒绝处理....");
            throw new BizException("非api渠道用户，拒绝处理....");
        }
    } ;

    @Override
    public RabbitMqProcessResponse handle(RepayResultRabbitMqRequest request) {
        logger.info("拍拍贷接收主动还款结果消息 : " + JSON.toJSON(request));
        RepayOrder repayOrder = repayBasicService
        		    .queryBySerialAndChannel(request.getRepaymentId(), request.getChannel());
        LendOrder lendOrder = lendBasicService
        		    .queryByOrderNoAndChannel(request.getOrderNo(), repayOrder.getChannel());
        //主动还款结果通知
        ppdRepayNotifyService.manualRepayResultNotify(lendOrder,repayOrder,request);

        // 还款成功后 推送 单计提通知 [还款成功、借款成功、逾期]
        if (RepayOrderStatusEnum.REPAY_SUCCESS.name().equals(repayOrder.getStatus())) {
        	LoanAccrualRabbitMqRequest req = new LoanAccrualRabbitMqRequest();
        	req.setChannel(request.getChannel());
        	req.setOrderNos(Arrays.asList(request.getOrderNo()));
        	req.setLimitChangeType(LimitChangeEnum.UP);
            req.setUid(lendOrder.getUid());
        	channelcoreProductImpl.sendRouterEventExceedMsg(request.getChannel(), "channelcore.queue.loanCalc", req);
        }
        return (RabbitMqProcessResponse) convertToDto(null);
    } ;


    private PPdActiveRepayNotifyBo convertDtoActiveRepay ( List<OrderPlanResp> stagesPlan) {
    	PPdActiveRepayNotifyBo activeRepayNotify = 
    			PPdActiveRepayNotifyBo.builder().build() ;
    	stagesPlan.forEach(plan -> {
    		activeRepayNotify.setAmount((null==activeRepayNotify.getAmount())?plan.getAmount():
    			(activeRepayNotify.getAmount()+plan.getAmount()));
    		activeRepayNotify.setPrincipleAmount((null==activeRepayNotify.getPrincipleAmount())?plan.getPrincipal():
    			(activeRepayNotify.getPrincipleAmount()+plan.getPrincipal()));
    		activeRepayNotify.setInterestFee((null==activeRepayNotify.getInterestFee())?plan.getFee():
    			(activeRepayNotify.getInterestFee()+plan.getFee()));
    		//// 总逾期
    		if (null == activeRepayNotify.getOverdueFee()) {
    			activeRepayNotify.setOverdueFee(plan.getLateFee() + plan.getInterest());
    		} else {
    			activeRepayNotify.setOverdueFee(plan.getLateFee() + plan.getInterest() 
    			    + activeRepayNotify.getOverdueFee());
    		} ;
    		/// 其它费用
    		if (null == activeRepayNotify.getOtherFee()) {
    			activeRepayNotify.setOtherFee(plan.getPrepaymentFee() + plan.getWarrantyFee());
    		} else {
    			activeRepayNotify.setOtherFee(plan.getPrepaymentFee() + plan.getWarrantyFee()
    			+ activeRepayNotify.getOtherFee());
    		} ;
    	});
    	activeRepayNotify.setOverdueList(Maps.newHashMap());
        activeRepayNotify.setRemark(String.format("本金:%s元，利息%s元，罚息%s元", formatAmount(activeRepayNotify.getPrincipleAmount()),
                formatAmount(activeRepayNotify.getInterestFee()),formatAmount(activeRepayNotify.getOverdueFee())));
		return activeRepayNotify ;
	} ;
    
	private String formatAmount (Integer intValue) {
		double doubleValue = BigDecimal.valueOf(intValue).divide(BigDecimal.valueOf(100))
				.doubleValue();
        DecimalFormat percentFormat = new DecimalFormat("0.00");

        return percentFormat.format(doubleValue);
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
