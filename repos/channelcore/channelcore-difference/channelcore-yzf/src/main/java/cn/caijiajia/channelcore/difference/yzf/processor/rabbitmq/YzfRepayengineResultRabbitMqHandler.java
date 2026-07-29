package cn.caijiajia.channelcore.difference.yzf.processor.rabbitmq;

import cn.caijiajia.channelcore.constants.enums.LendStatus;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.entity.mqdto.YzfNotifOutDTO;
import cn.caijiajia.channelcore.difference.yzf.entity.mqdto.YzfOfflineRepayNotifyBo;
import cn.caijiajia.channelcore.difference.yzf.enums.YzfRepayTypeEnum;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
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
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.repayengine.common.msg.PlanRepayEnhanceDetail;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@RabbitMqHandler(routeName = YzfSystemConstant.RouteName_Code, routeKey = "channelcore.queue.order.repayResult", describe = "【消息】翼支付入账结果消息")
public class YzfRepayengineResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {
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
        logger.info("翼支付接收入账结果结果消息 : {}", JSON.toJSONString(request));
        //仅仅获取还款入账明细列表
        String channel = HttpReqContextLocal.getChannel();
        List<PlanRepayDetail> repayDetailList = request.getRepayDetailList();
        Set<String> orderNoMap = new HashSet();
        if (CollectionUtils.isNotEmpty(repayDetailList)) {
            RepayOrder repayOrder = repayBasicService.queryByInnerSerial(request.getBizSerial());

            for (PlanRepayDetail repayDetail : repayDetailList) {
                orderNoMap.add(repayDetail.getOrderNo());
            }
            Iterator<String> iterator = orderNoMap.iterator();
            while (iterator.hasNext()) {
                String orderNo = iterator.next();

                //翼支付自动代扣，主动还款，人工扣款走的都是甜橙发起的，不需要推送
                if ((RepayWay.AUTO_DEDUCT == request.getRepayWay() || RepayWay.MANUAL_REPAY == request.getRepayWay() || RepayWay.MANUAL_DEDUCT == request.getRepayWay()) && Objects.nonNull(repayOrder)) {
                    continue;
                }
                LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(orderNo, channel);
                if (lendOrder == null) {
                    logger.warn("{}非本渠道入账订单，忽略", orderNo);
                    continue;
                }
                //根据订单号获取还款计划信息
                OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(orderNo).build());
                if (orderInfoResp != null) {
                    //结清更新为结清状态
                    if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())) {
                        lendBasicService.payOffByOrderNo(orderNo, request.getFinishedTime());
                    }
                    //直接调用还款结果查询接口返回消息体
                    YzfOfflineRepayNotifyBo offlineRepayNotifyBo = getPlanInfo(lendOrder, request);
                    //推送还款结果
                    YzfNotifOutDTO outDto = commonService.egressPost(lendOrder.getChannel(), "repayPlanNotify", offlineRepayNotifyBo, YzfNotifOutDTO.class);
                    if (!outDto.getSuccess() && !"900005".equals(outDto.getErrorCode())) {
                        logger.warn("返回结果非成功! code:" + outDto.getErrorCode() + ";mgs:" + outDto.getErrorMsg());
                        throw new ServiceException(new RuntimeException(outDto.getErrorMsg()));
                    }

                }
            }
        }
        return (RabbitMqProcessResponse) convertToDto(null);
    }

    private YzfOfflineRepayNotifyBo getPlanInfo(LendOrder lendOrder, RepayApplyResultMsg request) {
        //获取还款计划
        List<String> stages = request.getRepayDetailList().stream().map(PlanRepayDetail::getStagePlanNo).collect(Collectors.toList());
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());
        List<OrderPlanResp> planRespList = orderInfoResp.getPlans().stream().filter(plan -> stages.contains(plan.getStagePlanNo())).collect(Collectors.toList());
        logger.info("本次还款包含的分期为：{}", JSON.toJSONString(planRespList));

        //逾期全额部分还款渠道要求合并推
        if(orderInfoResp.getExceedDay() > 0 && Objects.nonNull(orderInfoResp.getLeftAmount()) && orderInfoResp.getLeftAmount() > 0){
            return buildOfflineOverduePartRepayNotify(request,lendOrder.getOrderNo(),lendOrder.getSerial());
        }

        //逾期还款+有减免合并推
        if(planRespList.stream().anyMatch(e -> getReduceAmount(e)  > 0 && !"M0".equals(e.getExceedStatus()))){
            return buildOfflineOverduePartRepayNotify(request,lendOrder.getOrderNo(),lendOrder.getSerial());
        }

        YzfOfflineRepayNotifyBo offlineRepayNotifyBo = YzfOfflineRepayNotifyBo.builder().build();
        offlineRepayNotifyBo.setOrderNo(lendOrder.getSerial());
        List<YzfOfflineRepayNotifyBo.OffLineRepayOrderInfo> offLineRepayOrderInfoList = new ArrayList<>();
        offlineRepayNotifyBo.setOffLineRepayOrderInfoList(offLineRepayOrderInfoList);

        List<PlanRepayEnhanceDetail> repayEnhanceDetailList = request.getRepayEnhanceDetailList();
        Map<String, PlanRepayEnhanceDetail> repayDetailMap = repayEnhanceDetailList.stream().collect(Collectors.toMap(PlanRepayEnhanceDetail::getStagePlanNo, Function.identity()));
        if (CollectionUtils.isNotEmpty(planRespList)) {
            for (OrderPlanResp planResponse : planRespList) {
                PlanRepayEnhanceDetail repayEnhanceDetail = repayDetailMap.get(planResponse.getStagePlanNo());
                YzfOfflineRepayNotifyBo.OffLineRepayOrderInfo offLineRepayOrderInfo = YzfOfflineRepayNotifyBo.OffLineRepayOrderInfo.builder().build();
                offLineRepayOrderInfo.setPeriod(planResponse.getStageNo());
                offLineRepayOrderInfo.setOutRepayNo(request.getBizSerial());
                offLineRepayOrderInfo.setRepayType(convertRepayType(planResponse, request.getFinishedTime()));
                offLineRepayOrderInfo.setCurrentTotal(repayEnhanceDetail.getRepaymentAmount());
                offLineRepayOrderInfo.setCurrentInstallPrincipal(repayEnhanceDetail.getRepaymentPrincipal());
                offLineRepayOrderInfo.setCurrentInstallFee(repayEnhanceDetail.getRepaymentFee());
                offLineRepayOrderInfo.setCurrentInterest(repayEnhanceDetail.getRepaymentInterest());
                offLineRepayOrderInfo.setCurrentServiceFee(repayEnhanceDetail.getRepaymentEarlySettleFee());
                offLineRepayOrderInfo.setCurrentAssuranceFee(repayEnhanceDetail.getRepaymentWarrantyFee());
                offLineRepayOrderInfo.setCurrentOverdueFineFee(repayEnhanceDetail.getRepaymentLateFee());
                offLineRepayOrderInfoList.add(offLineRepayOrderInfo);
            }
        }
        return offlineRepayNotifyBo;
    }

    private YzfOfflineRepayNotifyBo buildOfflineOverduePartRepayNotify(RepayApplyResultMsg request, String orderNo, String serial) {
        YzfOfflineRepayNotifyBo offlineRepayNotifyBo = YzfOfflineRepayNotifyBo.builder().build();
        offlineRepayNotifyBo.setOrderNo(serial);
        List<PlanRepayEnhanceDetail> repayEnhanceDetailList = request.getRepayEnhanceDetailList();
        if (CollectionUtils.isNotEmpty(repayEnhanceDetailList)) {
            Map<String, List<PlanRepayEnhanceDetail>> repayDetailMap = repayEnhanceDetailList.stream().collect(Collectors.groupingBy(PlanRepayEnhanceDetail::getOrderNo, Collectors.toList()));
            List<PlanRepayEnhanceDetail> orderRepayEnhanceDetails = repayDetailMap.get(orderNo);
            int repayAmount = orderRepayEnhanceDetails.stream().mapToInt(PlanRepayEnhanceDetail::getRepaymentAmount).sum();
            int repayPrincipal = orderRepayEnhanceDetails.stream().mapToInt(PlanRepayEnhanceDetail::getRepaymentPrincipal).sum();
            int repayFee = orderRepayEnhanceDetails.stream().mapToInt(PlanRepayEnhanceDetail::getRepaymentFee).sum();
            int repayInterest = orderRepayEnhanceDetails.stream().mapToInt(PlanRepayEnhanceDetail::getRepaymentInterest).sum();
            int repayWarrantyFee = orderRepayEnhanceDetails.stream().mapToInt(PlanRepayEnhanceDetail::getRepaymentWarrantyFee).sum();
            int repayEarlySettleFee = orderRepayEnhanceDetails.stream().mapToInt(PlanRepayEnhanceDetail::getRepaymentEarlySettleFee).sum();
            int repayLateFee = orderRepayEnhanceDetails.stream().mapToInt(PlanRepayEnhanceDetail::getRepaymentLateFee).sum();
            List<Integer> stages = orderRepayEnhanceDetails.stream().map(PlanRepayEnhanceDetail::getStage).collect(Collectors.toList());
            Integer maxStage = Collections.max(stages);
            Integer minStage = Collections.min(stages);

            YzfOfflineRepayNotifyBo.OffLineRepayOrderInfo offLineRepayOrderInfo = YzfOfflineRepayNotifyBo.OffLineRepayOrderInfo.builder().build();
            offLineRepayOrderInfo.setPeriod(minStage);
            offLineRepayOrderInfo.setEndPeriod(maxStage);
            offLineRepayOrderInfo.setOutRepayNo(request.getBizSerial());
            offLineRepayOrderInfo.setRepayType(YzfRepayTypeEnum.OVERDUE_ALL_PART_REPAY.getCode());
            offLineRepayOrderInfo.setCurrentTotal(repayAmount);
            offLineRepayOrderInfo.setCurrentInstallPrincipal(repayPrincipal);
            offLineRepayOrderInfo.setCurrentInstallFee(repayFee);
            offLineRepayOrderInfo.setCurrentInterest(repayInterest);
            offLineRepayOrderInfo.setCurrentServiceFee(repayEarlySettleFee);
            offLineRepayOrderInfo.setCurrentAssuranceFee(repayWarrantyFee);
            offLineRepayOrderInfo.setCurrentOverdueFineFee(repayLateFee);
            offlineRepayNotifyBo.setOffLineRepayOrderInfoList(Lists.newArrayList(offLineRepayOrderInfo));
        }
        return offlineRepayNotifyBo;
    }

    private String convertRepayType(OrderPlanResp planResponse, Date finishedTime) {
        if ((Objects.nonNull(planResponse.getRepaidAt()) && planResponse.getRepaidAt().before(planResponse.getRepaymentDate())) || (Objects.nonNull(finishedTime) && finishedTime.before(planResponse.getRepaymentDate()))) {
            return YzfRepayTypeEnum.EARLY_PAY_OFF.getCode();
        } else if (!"M0".equals(planResponse.getExceedStatus())) {
            Integer leftAmount = planResponse.getLeftAmount();
            if(StagePlanStatus.LENDING.name().equals(planResponse.getLendStatus()) || (Objects.nonNull(leftAmount) && leftAmount > 0)){
                return YzfRepayTypeEnum.OVERDUE_ALL_PART_REPAY.getCode();
            }
            return YzfRepayTypeEnum.OVERDUE_REPAY.getCode();
        } else {
            return YzfRepayTypeEnum.NORMAL.getCode();
        }
    }

    private Integer getReduceAmount(OrderPlanResp stagePlan){
        return getAmount(stagePlan.getWorkOrderFeeDownAmount()) + getAmount(stagePlan.getWorkOrderWarrantyFeeDownAmount()) + getAmount(stagePlan.getWorkOrderLateFeeDownAmount()) + getAmount(stagePlan.getWorkOrderInterestDownAmount());
    }

    private int getAmount(Integer amount){
        if(Objects.isNull(amount)) return 0;
        return amount;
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
