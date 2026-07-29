package cn.caijiajia.channelcore.difference.vivo.processor.rabbitmq;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Resource;

import cn.caijiajia.channelcore.difference.vivo.service.BlockService;
import org.springframework.beans.factory.annotation.Autowired;

import com.alibaba.fastjson.JSON;
import com.xiaoleilu.hutool.util.StrUtil;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.entity.mqdto.VivoLendResultPushNotifyBo;
import cn.caijiajia.channelcore.difference.vivo.entity.mqdto.VivoLendResultPushNotifyBo.LendResultPushNotifyBoRepaymentPlan;
import cn.caijiajia.channelcore.difference.vivo.entity.mqdto.VivoLendResultPushNotifyBo.LendReultPushNotifyBoDebtDetail;
import cn.caijiajia.channelcore.difference.vivo.entity.mqdto.VivoNotifOutDTO;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoRequestBody;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendQueryReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.impl.LendQueryServiceImpl;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.bo.OrdersInfo.PlanInfo;
import cn.hutool.core.date.DateUtil;

@RabbitMqHandler(routeName = VivoSystemConstant.RouteName_Code, routeKey = "channelcore.queue.lendResult", describe = "【消息】借款结果消息")
public class VivoLendResultRabbitMqHandler extends AbsRabbitmqHandlerService<LendResultRabbitMqRequest, RabbitMqProcessResponse>{
	@Autowired
    private ILendBasicService lendBasicServiceImpl;
    @Resource
    private CommonService commonService;
	@Autowired
	private ICreditQueryService creditQueryServiceImpl;
	///////
	private static final String CONTEXT_USERAPPLY_OBJ = "context_userApply_object";
	@Autowired
	private LendQueryServiceImpl lendQueryServiceImpl;
	@Autowired
	private BlockService blockService;
	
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
		logger.info(StrUtil.format("VIVO接收借款结果消息 : {} ", JSON.toJSONString(request)));
		UserApply userApply = (UserApply)HttpReqContextLocal.getArgs()
                                            .get(CONTEXT_USERAPPLY_OBJ);
		LendOrder lendOrder = lendBasicServiceImpl.dealLendResult(request);
        if (lendOrder == null) {
            logger.warn("API用户在还呗APP借款或已经处理完毕的放款消息");
            return RabbitMqProcessResponse.builder().build();
        } ;
		VivoRequestBody requestBody = VivoRequestBody.builder().build();

        VivoLendResultPushNotifyBo.VivoLendResultPushNotifyBoBuilder bo = VivoLendResultPushNotifyBo.builder();
        bo.openId(lendOrder.getCuid());
        bo.creditRefNo(userApply.getSerial());
        bo.transRefNo(lendOrder.getSerial());
        bo.partnerTransRefNo(lendOrder.getOrderNo());
        String status = LendOrderStatusEnum.LEND_SUCCESS.name().equals(lendOrder.getLoanStatus())?
        		"00":"02";
        bo.status(status);
        VivoLendResultPushNotifyBo.LendReultPushNotifyBoDebtDetail.LendReultPushNotifyBoDebtDetailBuilder debtRecord 
                          = LendReultPushNotifyBoDebtDetail.builder();
        debtRecord.transRefNo(lendOrder.getSerial());
        debtRecord.partnerTransRefNo(lendOrder.getOrderNo());
        debtRecord.transAmt(lendOrder.getAmount().intValue());
        debtRecord.installTotalCnt(lendOrder.getStage());
        debtRecord.transTime(DateUtil.format(lendOrder.getCreatedAt(), "yyyyMMdd HHmmss"));
        if (status.equals("02")) {
        	bo.waitingDays(1);//等待天数
        } ;
        if (status.equals("00")) {
        	OrdersInfo orderInfo = lendQueryServiceImpl
        			   .lendQuery(LendQueryReq.builder().orderNo(lendOrder.getOrderNo()).uid(lendOrder.getUid()).build());
			debtRecord.yearInterest(String.format("%.6f",orderInfo.getOriginAnnualFeeRate().doubleValue()/100));
			debtRecord.dayInterest(String.format("%.6f",orderInfo.getFeeRate().doubleValue()/30));
			debtRecord.yearTotalFeeRate(String.format("%.6f",orderInfo.getOriginAnnualFeeRate().doubleValue()/100));
			debtRecord.dayTotalFeeRate(String.format("%.6f",orderInfo.getFeeRate().doubleValue()/30));
        	debtRecord.status("00");
        	bo.waitingDays(0);
        	debtRecord.loanTime(DateUtil.format(request.getLendResultTime(), "yyyyMMdd HHmmss"));
        	List<PlanInfo> orderPlan = orderInfo.getPlanInfoList();
        	List<LendResultPushNotifyBoRepaymentPlan> planList = new ArrayList<LendResultPushNotifyBoRepaymentPlan>();
        	for (PlanInfo planInfo : orderPlan) {
        		LendResultPushNotifyBoRepaymentPlan.LendResultPushNotifyBoRepaymentPlanBuilder lrpnb = LendResultPushNotifyBoRepaymentPlan.builder();
        		lrpnb.transRefNo(lendOrder.getSerial());
        		lrpnb.installTotalCnt(lendOrder.getStage());
        		lrpnb.installCnt(planInfo.getStageNo());
        		lrpnb.totalAmt(planInfo.getAmount());
        		lrpnb.actualTotalAmt(planInfo.getPaidAmount());//实还总金额
        		lrpnb.payPrincipalAmt(planInfo.getPrincipal());
        		lrpnb.actualPayPrincipalAmt(planInfo.getPaidPrincipal());//实还本金金额
        		lrpnb.payInteAmt(planInfo.getFee());//应还利息金额
        		lrpnb.actualPayInteAmt(planInfo.getPaidFee());//实还利息金额
        		lrpnb.payFineInteAmt(planInfo.getInterest());//应还罚息金额
        		lrpnb.actualPayFineInteAmt(planInfo.getPaidInterest());//实还罚息金额
        		lrpnb.payFee(planInfo.getPrepaymentFee());//应还手续费
        		lrpnb.actualPayFee(planInfo.getPaidPrepaymentFee());//实还手续费
        		lrpnb.payOtherAmt(planInfo.getWarrantyFee());//应还其他费用
        		lrpnb.actualPayOtherAmt(planInfo.getPaidWarrantyFee());//实还其他费用
        		lrpnb.payOffFlag("N");
        		lrpnb.payDate(DateUtil.format(planInfo.getRepaymentDate(),"yyyyMMdd"));
        		lrpnb.payStatus("00");
				lrpnb.reductionTotalAmt(planInfo.getCouponFeeDownAmount() + planInfo.getCouponWarrantyFeeDownAmount());
				lrpnb.reductionInteAmt(planInfo.getCouponFeeDownAmount());
				lrpnb.reductionOtherAmt(planInfo.getCouponWarrantyFeeDownAmount());
        		planList.add(lrpnb.build());
			}
        	debtRecord.repaymentPlanList(planList);
        }
        bo.debtRecord(debtRecord.build());

		Integer blockDays = blockService.blockDays(lendOrder.getUid());
		if (blockDays > 0) {
			bo.waitingDays(blockDays);
		}

		requestBody.setData(bo.build());
        VivoNotifOutDTO notifOut = commonService.egressPost(lendOrder.getChannel(), "lendResultNotify", requestBody, VivoNotifOutDTO.class);
        if (notifOut.getBizContent()==null||!notifOut.getBizContent().equals("Y")) {
            throw new ServiceException(new RuntimeException(notifOut.getErrorMsg()));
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
