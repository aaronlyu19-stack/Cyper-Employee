package cn.caijiajia.channelcore.difference.zhx.processor.rabbitmq;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Resource;

import cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay.ZhxRepayResultRequestV2;
import cn.caijiajia.channelcore.difference.zhx.enums.ZhxRepaySource;
import cn.caijiajia.channelcore.difference.zhx.enums.ZhxRepayStatus;
import cn.caijiajia.channelcore.difference.zhx.enums.ZhxRepayWay;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.integration.http.feign.repayengine.RepayengineFeignClient;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.msg.PlanRepayEnhanceDetail;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.vo.StagePlanItemVo;
import cn.caijiajia.repayengine.common.vo.StagePlanVo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import com.alibaba.fastjson.JSON;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.difference.zhx.entity.mqdto.ZhxNotifOutDto;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import org.springframework.beans.factory.annotation.Autowired;

@RabbitMqHandler(routeName = ZhxSystemConstant.ROUTENAME_CODE_VIVO
                    , routeKey = "channelcore.queue.repayengine.repayResult", describe = "【消息】融担入账结果消息")
public class ZhxRepayengineResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private CommonService commonService;
	@Autowired
	private RepayengineFeignClient repayFeignClient;

    
	@Override
	public void verifyParameter(RepayApplyResultMsg request) throws BizException {

	}

	@Override
	public RabbitMqProcessResponse handle(RepayApplyResultMsg request) throws ServiceException {
		logger.info("融担VIVO接收入账结果统一消息 : {}", JSON.toJSON(request));

		//线下还款+线上还款(APP渠道)
		if(request!=null && RepayWay.MANUAL_REPAY.equals(request.getRepayWay())){
			if(!"hbloandeal".equals(request.getRequestSource()) || RepayStatus.FAILURE.equals(request.getStatus())){
				//还呗APP主动还款--转人工扣款处理--判断当前借款订单是否存在
				logger.warn("线下还款处理，过滤主动还款，无需处理....bizSerial:"+request.getBizSerial());
				return RabbitMqProcessResponse.builder().build();
			}

		}

		if(request!=null && !RepayWay.MANUAL_REPAY.equals(request.getRepayWay()) && RepayStatus.FAILURE.equals(request.getStatus())){
			logger.warn("非用户主动还款失败，无需处理....bizSerial:"+request.getBizSerial());
			return RabbitMqProcessResponse.builder().build();
		}


		Map<String, String> params = new HashMap<>();
		params.put("bizSerial", request.getBizSerial());

		//仅获取还款入账明细列表
		String channel = HttpReqContextLocal.getChannel();
		List<String> orderNos = request.getStageOrderNoList();
		//还款结果通知
		if (CollectionUtils.isNotEmpty(orderNos)) {

			ZhxRepayResultRequestV2 zhxRepayResultRequestV2 =new ZhxRepayResultRequestV2();
			List<ZhxRepayResultRequestV2.RepayOrderBO> repayOrderBoList= new ArrayList<>();
			for (String orderNo : orderNos) {
				LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(orderNo, channel);
				if (lendOrder == null) {
					logger.warn("非本渠道入账订单，无需处理....bizSerial:{}", orderNo);
					continue;
				}
				zhxRepayResultRequestV2.setUserId(lendOrder.getCuid());
				//根据订单号获取还款计划信息
				OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(orderNo).build());
				if (orderInfoResp != null) {
					//结清更新为结清状态
					if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name()) &&
							!LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
						lendBasicService.payOffByOrderNo(orderNo, request.getFinishedTime());
					}

					ZhxRepayResultRequestV2.RepayOrderBO repayOrderBO= new ZhxRepayResultRequestV2.RepayOrderBO();
					generateZHXRepayResponseNew(repayOrderBO, request, lendOrder, orderInfoResp);
					repayOrderBoList.add(repayOrderBO);
				}
			}

			if(!repayOrderBoList.isEmpty()){
				//构建线下还款消息通知
				buildRepayResultNotify(zhxRepayResultRequestV2, request, channel);
				zhxRepayResultRequestV2.setRepayOrderBO(repayOrderBoList);
				logger.info("融担VIVO还款通知回调前置统一消息 : {}", JSON.toJSON(zhxRepayResultRequestV2));
				ZhxNotifOutDto notifOut = commonService.egressPost(ZhxSystemConstant.ROUTENAME_CODE_VIVO,
						"fgRepayResultNotify", zhxRepayResultRequestV2, ZhxNotifOutDto.class);

				String bizContent = notifOut.getBizContent();
				if (StringUtils.isBlank(bizContent)) {
					logger.warn("通知融担前置还款结果返回数据异常 fgRepayResultNotify , 请检查相关参数");
					throw new ServiceException(new RuntimeException("通知融担前置还款结果返回数据异常"));
				}
				String result = JSON.parseObject(bizContent).getString("result");
				String reasonMsg = JSON.parseObject(bizContent).getString("reasonMsg");
				if ("S".equals(result)) {
					logger.info("通知融担前置还款结果消息已发送--融担前置返回正常");
				}else{
					if (StringUtils.isBlank(reasonMsg)) reasonMsg = "未知异常";
					throw new ServiceException(new RuntimeException(reasonMsg));
				}
			}
		}
		return convertToDto(null);

	}

	private static void buildRepayResultNotify(ZhxRepayResultRequestV2 zhxRepayResultRequestV2, RepayApplyResultMsg request, String channel) {
		zhxRepayResultRequestV2.setChannel(channel);
		zhxRepayResultRequestV2.setSetlRepayId(request.getBizSerial());
		zhxRepayResultRequestV2.setResultTime(request.getFinishedTime().getTime());
		if(channel.equals(request.getRequestSource())){
			zhxRepayResultRequestV2.setRepaySource(ZhxRepaySource.CHANNEL_MANUAL.name());
		}else if("hbloandeal".equals(request.getRequestSource())){
			zhxRepayResultRequestV2.setRepaySource(ZhxRepaySource.APP.name());
		}else if("accountingoperation".equals(request.getRequestSource())){
			zhxRepayResultRequestV2.setRepaySource(ZhxRepaySource.AO.name());
		}else if(request.getRequestSource().startsWith("autodeduct_")){
			zhxRepayResultRequestV2.setRepaySource(ZhxRepaySource.AUTO_DEDUCT.name());
		}else{
			zhxRepayResultRequestV2.setRepaySource(ZhxRepaySource.OTHER.name());
		}

		// 按批扣还款状态赋值响应结果
		if (RepayStatus.SUCCESS.equals(request.getStatus())) {
			zhxRepayResultRequestV2.setRepayStatus(ZhxRepayStatus.REPAY_SUCCESS.name());
		}else if (RepayStatus.PART_SUCCESS.equals(request.getStatus())) {
			zhxRepayResultRequestV2.setRepayStatus(ZhxRepayStatus.PART_SUCCESS.name());
		}else if (RepayStatus.FAILURE.equals(request.getStatus())) {
			zhxRepayResultRequestV2.setRepayStatus(ZhxRepayStatus.REPAY_FAIL.name());
		}else if (RepayStatus.INIT_ABORT.equals(request.getStatus())) {
			zhxRepayResultRequestV2.setRepayStatus(ZhxRepayStatus.SUBMIT_FAIL.name());
		}else{
			//处理中
			zhxRepayResultRequestV2.setRepayStatus(ZhxRepayStatus.PROCESSING.name());
		}
		if(RepayWay.MANUAL_REPAY.equals(request.getRepayWay())){
			//APP主动还款转人工还款
			zhxRepayResultRequestV2.setRepayWay(ZhxRepayWay.MANUAL_DEDUCT.name());
		}else{
			zhxRepayResultRequestV2.setRepayWay(request.getRepayWay().name());
		}
		zhxRepayResultRequestV2.setMessage(request.getMessage());
	}

	@Override
	public Object convertToDo(Request var1) {
		return null;
	}

	@Override
	public RabbitMqProcessResponse convertToDto(Object var1) {
		return RabbitMqProcessResponse.builder().build();
	}

	private void generateZHXRepayResponseNew(ZhxRepayResultRequestV2.RepayOrderBO repayOrderBO, RepayApplyResultMsg repayApplyResultMsg,
											 LendOrder lendOrder, OrderInfoResp orderInfoResp) {

		repayOrderBO.setThirdOrderNo(lendOrder.getSerial());
		//期次
		List<Integer> stageNoList= repayApplyResultMsg.getRepayEnhanceDetailList().stream()
				.filter(detail->lendOrder.getOrderNo().equals(detail.getOrderNo()))
				.map(PlanRepayEnhanceDetail::getStage)
				.collect(Collectors.toList());
		repayOrderBO.setPeriodNos(stageNoList);
		repayOrderBO.setSuccessAmount(repayApplyResultMsg.getSuccessAmount());

		Map<String,String> params=new HashMap<>();
		params.put("bizSerial",repayApplyResultMsg.getBizSerial());
		RepayApplyResultResp repayApplyResultResp = repayFeignClient.queryApplyResult(params);

		// 还款结果明细组装
		Map<String, Integer> stageNoMap = Maps.newHashMap();
		if(orderInfoResp.getPlans()!=null){
			for (OrderPlanResp plan : orderInfoResp.getPlans()) {
				stageNoMap.put(plan.getStagePlanNo(), plan.getStageNo());
			}
		}

		//如果是多笔订单，需要进行数据拆分
		if (repayApplyResultResp!=null && repayApplyResultResp.getStageOrderNoList()!=null && repayApplyResultResp.getStageOrderNoList().size()>1) {
			//过滤repayDetailList
			List<StagePlanVo> stagePlanVoList = repayApplyResultResp.getRepayDetailList().stream().filter(detail -> detail.getOrderNo().equals(lendOrder.getOrderNo())).collect(Collectors.toList());
			//过滤stageOrderNoList
			List<String> stageOrderNoList = repayApplyResultResp.getStageOrderNoList().stream().filter(str -> str.equals(lendOrder.getOrderNo())).collect(Collectors.toList());
			//过滤stagePlanItemList
			List<StagePlanItemVo> stagePlanItemList = repayApplyResultResp.getStagePlanItemList().stream().filter(detail -> detail.getStageOrderNo().equals(lendOrder.getOrderNo())).collect(Collectors.toList());
			//过滤stagePlanNoList
			List<String> stagePlanNoList = stagePlanItemList.stream().map(StagePlanItemVo::getStagePlanNo).collect(Collectors.toList());
			repayApplyResultResp.setRepayDetailList(stagePlanVoList);
			repayApplyResultResp.setStageOrderNoList(stageOrderNoList);
			repayApplyResultResp.setStagePlanItemList(stagePlanItemList);
			repayApplyResultResp.setStagePlanNoList(stagePlanNoList);
			//成功入账金额
			Integer successAmount = stagePlanVoList.stream().filter(detail -> DeductStatus.DEDUCT_SUCCESS.equals(detail.getDeductStatus())
							|| DeductStatus.RECORD_SUCCESS.equals(detail.getDeductStatus()))
					.mapToInt(StagePlanVo::getRepayAmount).sum();
			repayApplyResultResp.setSuccessAmount(successAmount);
			repayOrderBO.setSuccessAmount(successAmount);
			//reduceAmount-订单减免金额，无法拆分
			//rebackAmount-本次还款返现金额，可以调用接口RepayFeignClient.queryRebackInfo：进行拆分（包括提前结清返现按订单维度+优惠返现按期次维度，再累计总额）
		}

		if (repayApplyResultResp!=null) {
			Integer successPrincipal = 0;
			Integer successFee = 0;
			Integer successWarrantyFee = 0;
			Integer successInterest = 0;
			Integer successLateFee = 0;
			Integer successPrepaymentFee = 0;
			List<ZhxRepayResultRequestV2.RepayCreditedDetailBO> repayDetailList = Lists.newArrayList();
			if (org.apache.commons.collections.CollectionUtils.isNotEmpty(repayApplyResultResp.getRepayDetailList())) {
				for (StagePlanVo stagePlanVo : repayApplyResultResp.getRepayDetailList()) {
					if ((DeductStatus.DEDUCT_SUCCESS.equals(stagePlanVo.getDeductStatus()) || DeductStatus.RECORD_SUCCESS.equals(stagePlanVo.getDeductStatus()))) {
						successPrincipal += stagePlanVo.getPrinciple();
						successFee += stagePlanVo.getFee();
						successWarrantyFee += stagePlanVo.getWarrantyFee();
						successInterest += stagePlanVo.getInterest();
						successLateFee += stagePlanVo.getLateFee();
						successPrepaymentFee += stagePlanVo.getEarlySettleFee();

						repayDetailList.add(ZhxRepayResultRequestV2.RepayCreditedDetailBO.builder()
								.stage(stageNoMap.get(stagePlanVo.getStagePlanNo()))
								.repayAmount(stagePlanVo.getRepayAmount())
								.principle(stagePlanVo.getPrinciple())
								.fee(stagePlanVo.getFee())
								.lateFee(stagePlanVo.getLateFee())
								.interest(stagePlanVo.getInterest())
								.warrantyFee(stagePlanVo.getWarrantyFee())
								.earlySettleFee(stagePlanVo.getEarlySettleFee())
								.resultTime(repayApplyResultMsg.getFinishedTime().getTime())
								.build());
					}
				}
			}
			repayOrderBO.setRepayCreditedDetailBO(repayDetailList);
			repayOrderBO.setSuccessPrincipal(successPrincipal);
			repayOrderBO.setSuccessFee(successFee);
			repayOrderBO.setSuccessWarrantyFee(successWarrantyFee);
			repayOrderBO.setSuccessInterest(successInterest);
			repayOrderBO.setSuccessLateFee(successLateFee);
			repayOrderBO.setSuccessPrepaymentFee(successPrepaymentFee);
		}

		// 按批扣还款状态赋值响应结果
		if (RepayStatus.SUCCESS.equals(repayApplyResultMsg.getStatus()) || RepayStatus.PART_SUCCESS.equals(repayApplyResultMsg.getStatus())) {
			//获取还款计划
			List<String> stages = repayApplyResultMsg.getStagePlanNoList();
			List<OrderPlanResp> planRespList = orderInfoResp.getPlans()
					.stream()
					.filter(plan -> stages.contains(plan.getStagePlanNo())).collect(Collectors.toList());
			String logJsonStr = JSON.toJSONString(planRespList);
			logger.info("本次还款包含的分期为：{}", logJsonStr);

			//遍历还款的具体期数，累加计算本次还款的金额数据
			if (org.apache.commons.collections.CollectionUtils.isNotEmpty(planRespList)) {
				int amount = 0;
				int principal = 0;
				int fee = 0;
				int warrantyFee = 0;
				int interest = 0;
				int lateFee = 0;
				int prepaymentFee = 0;
				for (OrderPlanResp plan : planRespList) {
					amount += plan.getAmount();
					principal += plan.getPrincipal();
					fee += plan.getFee();
					warrantyFee += plan.getWarrantyFee();
					interest += plan.getInterest();
					lateFee += plan.getLateFee();
					prepaymentFee += plan.getPrepaymentFee();
				}
				repayOrderBO.setAmount(amount);
				repayOrderBO.setPrincipal(principal);
				repayOrderBO.setFee(fee);
				repayOrderBO.setWarrantyFee(warrantyFee);
				repayOrderBO.setInterest(interest);
				repayOrderBO.setLateFee(lateFee);
				repayOrderBO.setPrepaymentFee(prepaymentFee);
			}
		}
	}

}
