package cn.caijiajia.channelcore.difference.bairong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.entity.mqdto.BairongNotifOutDTO;
import cn.caijiajia.channelcore.difference.bairong.entity.mqdto.BairongRepayPlanNotifyBo;
import cn.caijiajia.channelcore.difference.bairong.entity.mqdto.BairongRepayResultNotifyBo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.enums.PlanStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@RabbitMqHandler(routeName = BairongSystemConstant.RouteName_Code, routeKey = "channelcore.queue.order.repayResult", describe = "【消息】百融入账结果消息")
public class BairongRepayengineResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private CommonService commonService;
    @Autowired
    private IRepayBasicService repayBasicService;

    @Override
    public void verifyParameter(RepayApplyResultMsg request) throws BizException {
        if (CollectionUtils.isEmpty(request.getRepayDetailList())) {
            logger.warn("不存在还款入账明细列表，无需处理....");
            throw new BizException("不存在还款入账明细列表，无需处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(RepayApplyResultMsg request) throws ServiceException {
        logger.info("百融接收入账结果结果消息 : {}", JSON.toJSON(request));
        //仅仅获取还款入账明细列表
        String channel = HttpReqContextLocal.getChannel();
        List<PlanRepayDetail> repayDetailList = request.getRepayDetailList();
        Set<String> orderNoMap = new HashSet();
        RepayOrder repayOrder = repayBasicService.queryByInnerSerial(request.getBizSerial());
        if (CollectionUtils.isNotEmpty(repayDetailList)) {
            for (PlanRepayDetail repayDetail : repayDetailList) {
                orderNoMap.add(repayDetail.getOrderNo());
            }
            Iterator<String> iterator = orderNoMap.iterator();
            while (iterator.hasNext()) {
                String orderNo = iterator.next();

                    //如果是主动还款则不推送,仅仅更新订单为结清状态
                    if (RepayWay.MANUAL_REPAY == request.getRepayWay() && Objects.nonNull(repayOrder)) {
                        continue;
                    }
                    LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(orderNo, channel);
                    if(lendOrder==null){
                        logger.warn("{}非本渠道入账订单，忽略",orderNo);
                        continue;
                    }
                //根据订单号获取还款计划信息
                OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(orderNo).build());
                if (orderInfoResp != null) {
                    //结清更新为结清状态
                    if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())) {
                        lendBasicService.payOffByOrderNo(orderNo, request.getFinishedTime());
                    }
                    BairongRepayPlanNotifyBo requestBody = this.convertRepayPlanResponse(lendOrder, request,repayOrder);


                    // 推送还款结果
                    notifyRepayResult(lendOrder,request,orderInfoResp);

                    //推送还款计划
                    BairongNotifOutDTO notifOut = commonService.egressPost(channel, "repayPlanNotify", requestBody, BairongNotifOutDTO.class);
                    if (notifOut == null || notifOut.getCode() != 0) {
                    	if (notifOut != null && notifOut.getCode() == 50003) {
                    		logger.info("回调联通结果消息 {}" , notifOut.getMessage());
                    	} else {
                    		throw new ServiceException(new RuntimeException((notifOut == null)?"回调异常"
                    				:notifOut.getMessage()));
                    	}
                    }
                }

            }

        }
        return (RabbitMqProcessResponse) convertToDto(null);

    }

    /**
     * 推送还款结果
     */
    private void notifyRepayResult(LendOrder lendOrder,RepayApplyResultMsg request,OrderInfoResp orderInfoResp) {

        // 筛选出还款成功或记录成功的还款详情
        List<PlanRepayDetail> successPlanRepayDetails = request.getRepayDetailList().stream()
                .filter(repayDetail -> repayDetail.getOrderNo().equals(lendOrder.getOrderNo())
                        && (DeductStatus.DEDUCT_SUCCESS.equals(repayDetail.getDeductStatus())
                        || DeductStatus.RECORD_SUCCESS.equals(repayDetail.getDeductStatus())))
                .collect(Collectors.toList());

        // 如果没有成功还款的详情，则直接返回
        if(CollectionUtils.isEmpty(successPlanRepayDetails)){
            return;
        }

        // 根据阶段计划编号将还款计划响应信息分组
        Map<String, List<OrderPlanResp>> orderPlanRespMap = orderInfoResp.getPlans().stream().collect(Collectors.groupingBy(OrderPlanResp::getStagePlanNo));

        // 统计成功还款的期数和金额
        List<Integer> periods = Lists.newArrayList();
        Integer successAmount = 0;
        for (PlanRepayDetail successPlanRepayDetail : successPlanRepayDetails) {
            successAmount += successPlanRepayDetail.getRepayAmount();
            periods.add(orderPlanRespMap.get(successPlanRepayDetail.getStagePlanNo()).get(0).getStageNo());
        }

        // 成功金额 小于等于 0 则不通知
        if(successAmount <= 0){
            return;
        }

        // 构建还款结果通知对象
        BairongRepayResultNotifyBo bairongRepayResultNotifyBo = BairongRepayResultNotifyBo.builder()
                .loanId(Integer.parseInt(lendOrder.getSerial()))
                .swiftNumber(request.getBizSerial())
                .status(request.getSuccessAmount() > 0 ? 8001 : 8003)
                .repaymentType(convertRepaymentType(request.getRepayWay()))
                .periods(StringUtils.join(periods,","))
                .remark(request.getMessage())
                .amount(successAmount)
                .successTime(request.getFinishedTime().getTime())
                .build();

        // 发送还款结果通知
        commonService.egressPost(lendOrder.getChannel(), "repayResultNotify", bairongRepayResultNotifyBo, BairongNotifOutDTO.class);
    }

    /**
     * 还款方式转换
     * 1-主动还款
     * 2-自动批扣
     * 3-线下还款
     * 4-其他
     * @param repayWay
     * @return
     */
    public Integer convertRepaymentType(RepayWay repayWay ){
        switch (repayWay){
            case AUTO_DEDUCT:
                return  2;
            case AO_OFFLINE:
            case MANUAL_DEDUCT:
                return 3;
            case MANUAL_REPAY:
                return 1;
            default:
                return 4;
        }
    }

    private BairongRepayPlanNotifyBo convertRepayPlanResponse(LendOrder lendOrder, RepayApplyResultMsg request,RepayOrder repayOrder) {
        BairongRepayPlanNotifyBo bairongRepayPlanResponse = BairongRepayPlanNotifyBo.builder().build();
        bairongRepayPlanResponse.setLoanId(Integer.parseInt(lendOrder.getSerial()));
        //获取还款计划
        List<String> stages = request.getRepayDetailList().stream().map(PlanRepayDetail::getStagePlanNo).collect(Collectors.toList());
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());
        List<OrderPlanResp> planRespList = orderInfoResp.getPlans()
                .stream()
                .filter(plan -> stages.contains(plan.getStagePlanNo())).collect(Collectors.toList());
        logger.info("本次还款包含的分期为：{}", JSON.toJSON(planRespList));

        List<BairongRepayPlanNotifyBo.RepayPlan> bairongRepayPlanList = new ArrayList<>();
        bairongRepayPlanResponse.setRepayPlan(bairongRepayPlanList);
        if (CollectionUtils.isNotEmpty(planRespList)) {
            for (OrderPlanResp planResponse : planRespList) {
                BairongRepayPlanNotifyBo.RepayPlan bairongRepayPlan = BairongRepayPlanNotifyBo.RepayPlan.builder().build();
                //百融还款计划状态码和还呗标准文档一致
                bairongRepayPlan.setStatus(PlanStatusEnum.from(planResponse.getLendStatus(), planResponse.getExceedStatus()));
                bairongRepayPlan.setPeriodNo(planResponse.getStageNo());
                bairongRepayPlan.setRepaymentType(convertRepayType(planResponse.getDeductType(),repayOrder));
                bairongRepayPlan.setRepayAmount(planResponse.getAmount());
                bairongRepayPlan.setRepayPrincipal(planResponse.getPrincipal());
                bairongRepayPlan.setRepayInterest(planResponse.getFee());
                bairongRepayPlan.setRepayPenaltyInt(planResponse.getInterest());
                bairongRepayPlan.setRepayBreakFee(planResponse.getPrepaymentFee());
                bairongRepayPlan.setRepayGuaranteeFee(planResponse.getWarrantyFee());
                bairongRepayPlan.setAlreadyRepayAmount(planResponse.getAmount() - planResponse.getLeftAmount());
                bairongRepayPlan.setAlreadyRepayPrincipal(planResponse.getPrincipal() - planResponse.getLeftPrincipal());
                bairongRepayPlan.setAlreadyRepayInterest(planResponse.getFee() - planResponse.getLeftFee());
                bairongRepayPlan.setAlreadyRepayPenaltyInt(planResponse.getInterest() - planResponse.getLeftInterest());
                bairongRepayPlan.setAlreadyRepayBreakFee(planResponse.getPrepaymentFee() - planResponse.getLeftPrepaymentFee());
                bairongRepayPlan.setAlreadyRepayGuaranteeFee(planResponse.getWarrantyFee() - planResponse.getLeftWarrantyFee());
                bairongRepayPlan.setDueTime(planResponse.getRepaymentDate().getTime());
                bairongRepayPlan.setCanRepayTime(planResponse.getRepaymentDate().getTime());
                bairongRepayPlan.setSuccessTime(planResponse.getRepaidAt() == null ? null : planResponse.getRepaidAt().getTime());
                bairongRepayPlanList.add(bairongRepayPlan);
            }
        }
        return bairongRepayPlanResponse;
    }

    private Integer convertRepayType(String payType,RepayOrder repayOrder) {
        switch (payType) {
            case "MANUAL_REPAY":
                if(Objects.isNull(repayOrder)){
                    return 3;
                }else{
                    return 1;
                }
            case "AUTO_DEDUCT":
                return 2;
            case "AO_OFFLINE":
            case "OUTER_OFFLINE":
            case "OFFLINE_REPAY":
                return 3;
            default:
                return 4;
        }
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}
