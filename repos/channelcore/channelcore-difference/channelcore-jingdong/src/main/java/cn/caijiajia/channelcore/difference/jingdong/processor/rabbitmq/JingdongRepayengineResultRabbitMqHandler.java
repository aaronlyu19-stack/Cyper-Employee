package cn.caijiajia.channelcore.difference.jingdong.processor.rabbitmq;

import cn.caijiajia.channelcore.constants.enums.Indicator;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.entity.mqdto.JingdongRepayengineResultNotifyBo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRepaymentPlan;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.difference.jingdong.service.JingdongStagePlanService;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@RabbitMqHandler(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "channelcore.queue.order.repayResult", describe = "【消息】京东入账结果消息")
public class JingdongRepayengineResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private CommonService commonService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private IRepayBasicService repayBasicService;
    @Autowired
    private JingdongStagePlanService jingdongStagePlanService;

    @Override
    public void verifyParameter(RepayApplyResultMsg request) throws BizException {
        if (CollectionUtils.isEmpty(request.getRepayDetailList())) {
            logger.warn("不存在还款入账明细列表，无需处理....");
            throw new BizException("不存在还款入账明细列表，无需处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(RepayApplyResultMsg request) throws ServiceException {
        logger.info("京东接收入账结果结果消息 : {}", JSON.toJSON(request));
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
                //如果是主动还款则不推送,仅仅更新订单为结清状态
                if (RepayWay.MANUAL_REPAY == request.getRepayWay() && Objects.nonNull(repayOrder)) {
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

                    // 还款结果通知
                    JingdongResponseBody  notifOut = notifyResult(orderInfoResp,lendOrder,request);
                    if (notifOut.getBizInfo() == null || ! RespJingdongSysCode.SUCCESS.getCode().equals(notifOut.getBizInfo().getBizCode())) {
                        throw new ServiceException(new RuntimeException(notifOut.getBizInfo().getBizMsg()));
                    }
                }

            }

        }
        return (RabbitMqProcessResponse) convertToDto(null);

    }


    /**
     * 处理并通知还款结果
     *
     * 该方法负责将接收到的订单信息和还款申请结果转换为京东要求的格式，并通过commonService推送结果给京东
     * 主要目的是为了向京东反馈还款计划的执行情况，确保双方的订单状态保持一致
     *
     * @param orderInfoResp 订单信息响应对象，包含订单的详细信息
     * @param lendOrder 借款订单对象，代表当前的借款订单
     * @param request 还款申请结果消息，包含还款申请的处理结果
     * @return JingdongResponseBody 京东API响应的封装对象，包含京东的响应数据
     */
    public JingdongResponseBody notifyResult(OrderInfoResp orderInfoResp, LendOrder lendOrder, RepayApplyResultMsg request){
        JingdongRepayengineResultNotifyBo requestBody = this.convertRepayengineResultResponse(orderInfoResp, lendOrder, request);
        //推送还款结果
        return commonService.egressPost(lendOrder.getChannel(), "repayPlanNotify",
                requestBody, JingdongResponseBody.class);

    }

    private JingdongRepayengineResultNotifyBo convertRepayengineResultResponse(OrderInfoResp orderInfoResp, LendOrder lendOrder, RepayApplyResultMsg request) {
        JingdongRepayengineResultNotifyBo jingdongRepayengineResultResponse = JingdongRepayengineResultNotifyBo.builder().build();
        jingdongRepayengineResultResponse.setBizCode(RespJingdongSysCode.SUCCESS.getCode());
        jingdongRepayengineResultResponse.setBizMsg(RespJingdongSysCode.SUCCESS.getMsg());
        jingdongRepayengineResultResponse.setMhtRepaymentNo(request.getBizSerial());
        jingdongRepayengineResultResponse.setPaymentNo(lendOrder.getSerial());
        jingdongRepayengineResultResponse.setRepaymentDealTime(DateUtil.convertSimpleTimeString(request.getFinishedTime()));
        jingdongRepayengineResultResponse.setRepaymentDealStatus("SUCCESS");
        jingdongRepayengineResultResponse.setRepaymentAmount(request.getSuccessAmount());
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(lendOrder.getUid()
                , lendOrder.getChannel());
        jingdongRepayengineResultResponse.setLoanTotalAmount(queryCreditResponse.getLimit());
        jingdongRepayengineResultResponse.setLoanSurplusAmount(queryCreditResponse.getMaxAmount());
        jingdongRepayengineResultResponse.setIsRepaymentSettle(("PAY_OFF".equals(orderInfoResp.getLendStatus())|| Indicator.Y.name().equals(orderInfoResp.getSoldPayoff()))? "1" : "0");
        //获取还款计划
        List<String> stages = request.getRepayDetailList().stream().map(PlanRepayDetail::getStagePlanNo).collect(Collectors.toList());
        List<OrderPlanResp> planRespList = orderInfoResp.getPlans()
                .stream()
                .filter(plan -> stages.contains(plan.getStagePlanNo())).collect(Collectors.toList());
        logger.info("本次还款包含的分期为：{}", JSON.toJSON(planRespList));
        //期数用逗号分隔
        List<String> stageNos = planRespList.stream().map(plan -> String.valueOf(plan.getStageNo())).collect(Collectors.toList());
        jingdongRepayengineResultResponse.setRepaymentPeriod(String.join(",", stageNos));
        //剩余总还款金额
        List<OrderPlanResp> notPayOffList = orderInfoResp.getPlans()
                .stream()
                .filter(plan -> !"PAY_OFF".equals(plan.getLendStatus()) && !Indicator.Y.name().equals(plan.getSoldPayoff()))
                .collect(Collectors.toList());
        jingdongRepayengineResultResponse.setSurplusRepaymentAmount(0);
        if (CollectionUtils.isNotEmpty(notPayOffList)) {
            notPayOffList.forEach(notPayOff -> jingdongRepayengineResultResponse.setSurplusRepaymentAmount(jingdongRepayengineResultResponse.getSurplusRepaymentAmount() + notPayOff.getLeftAmount()));
        }

        List<JingdongRepaymentPlan> repaymentPlanList = new ArrayList<>();
        jingdongRepayengineResultResponse.setRepaymentPlanList(repaymentPlanList);
        //遍历所有的还款计划
        if (CollectionUtils.isNotEmpty(orderInfoResp.getPlans())) {
            for (OrderPlanResp planResp : orderInfoResp.getPlans()) {
                //出让分期金额调整
                repayPlanService.dealSoldPayOffPlanResp(planResp);
                JingdongRepaymentPlan jingdongRepaymentPlan = new JingdongRepaymentPlan();
                Integer overdueDays=DateUtil.getDiffDays(planResp.getRepaymentDate(),DateUtil.getNewDate());
                jingdongRepaymentPlan.setPaymentPeriod(String.valueOf(planResp.getStageNo()));
                //第一期起息日为借款时间，第二期开始起息日为前一期的应还日期+1天
                jingdongRepaymentPlan.setInterestStartTime(planResp.getStageNo() == 1 ? DateUtil.convertSimpleTimeString(orderInfoResp.getLendTime()) : DateUtil.convertSimpleTimeString(new Date(orderInfoResp.getPlans().get(planResp.getStageNo() - 2).getRepaymentDate().getTime() + 86400000)));
                jingdongRepaymentPlan.setInterestEndTime(DateUtil.convertSimpleTimeString(planResp.getRepaymentDate()));
                jingdongRepaymentPlan.setRepaymentDate(DateUtil.convertSimpleTimeString(planResp.getRepaymentDate()));
                jingdongRepaymentPlan.setTotalAmount(planResp.getAmount());
                jingdongRepaymentPlan.setPrincipalAmount(planResp.getPrincipal());
                jingdongRepaymentPlan.setInterestAmount(planResp.getFee());
                jingdongRepaymentPlan.setPunishAmount(planResp.getLateFee() + planResp.getInterest());
                jingdongRepaymentPlan.setLiquidatedDamages(planResp.getPrepaymentFee());
                jingdongRepaymentPlan.setRepeatInterest(0);
                jingdongRepaymentPlan.setGuaranteeAmt(planResp.getWarrantyFee());
                jingdongRepaymentPlan.setPaymentStatus(jingdongStagePlanService.convertPlanStatus(planResp));
                jingdongRepaymentPlan.setRepaymentRealTime(jingdongStagePlanService.repaymentRealTime(planResp));
                jingdongRepaymentPlan.setRepaymentRealAmount(planResp.getAmount() - planResp.getLeftAmount());
                jingdongRepaymentPlan.setPrincipalRealAmount(planResp.getPrincipal() - planResp.getLeftPrincipal());
                jingdongRepaymentPlan.setInterestRealAmount(planResp.getFee() - planResp.getLeftFee());
                jingdongRepaymentPlan.setPoundageRealAmount(0);
                jingdongRepaymentPlan.setRealLiquidatedDamages(planResp.getPrepaymentFee() - planResp.getLeftPrepaymentFee());
                jingdongRepaymentPlan.setPunishRealAmount(planResp.getLateFee() + planResp.getInterest() - planResp.getLeftLateFee() - planResp.getLeftInterest());
                jingdongRepaymentPlan.setRealGuaranteeAmt(planResp.getWarrantyFee() - planResp.getLeftWarrantyFee());
                jingdongRepaymentPlan.setOverdueDays("OVERDUE".equals(jingdongRepaymentPlan.getPaymentStatus()) ? String.valueOf(overdueDays) : "0");
                jingdongRepaymentPlan.setAmount(planResp.getAmount());
                repaymentPlanList.add(jingdongRepaymentPlan);
            }
        }
        return jingdongRepayengineResultResponse;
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
