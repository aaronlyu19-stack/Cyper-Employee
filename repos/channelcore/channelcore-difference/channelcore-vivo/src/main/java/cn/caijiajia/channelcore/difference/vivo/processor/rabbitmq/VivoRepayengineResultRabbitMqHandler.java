package cn.caijiajia.channelcore.difference.vivo.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.entity.mqdto.VivoNotifOutDTO;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoRequestBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepayQueryResponse;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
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
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayNoticeService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.msg.PayResultItem;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.repayengine.common.msg.PlanRepayEnhanceDetail;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@RabbitMqHandler(routeName = VivoSystemConstant.RouteName_Code, routeKey = "channelcore.queue.repayengine.repayResult", describe = "【消息】VIVO入账结果消息")
public class VivoRepayengineResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {
    static final Joiner joiner = Joiner.on(",");
    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private CommonService commonService;
    @Resource
    private ICardBasicService cardBasicService;
    @Autowired
    private IRepayBasicService repayBasicService;
    @Autowired
    private IRepayNoticeService repayNoticeService;

    @Override
    public void verifyParameter(RepayApplyResultMsg request) throws BizException {
        repayNoticeService.rebackNotice(request);
        final Map<String, String> extInfoMap = request.getExtInfoMap();
        final String batchFlag = extInfoMap.get(CommonConsts.REPAY_BATCH_FLAG);
        if (CollectionUtils.isEmpty(request.getRepayDetailList()) && CommonConsts.REPAY_BATCH_ADD.equals(batchFlag)) {
            logger.warn("不存在还款入账明细列表，无需处理....");
            throw new BizException("不存在还款入账明细列表，无需处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(RepayApplyResultMsg request) throws ServiceException {
        logger.info("VIVO接收入账结果结果消息 : {}", JSON.toJSONString(request));
        //仅仅获取还款入账明细列表
        String channel = HttpReqContextLocal.getChannel();
        List<PlanRepayDetail> repayDetailList = request.getRepayDetailList();
        Map<String, List<PlanRepayDetail>> orderNoMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(repayDetailList)) {
            RepayOrder repayOrder = repayBasicService.queryByInnerSerial(request.getBizSerial());

            for (PlanRepayDetail repayDetail : repayDetailList) {
                List<PlanRepayDetail> detailList;
                if (CollectionUtils.isEmpty(orderNoMap.get(repayDetail.getOrderNo()))) {
                    detailList = new ArrayList<>();

                } else {
                    detailList = orderNoMap.get(repayDetail.getOrderNo());
                }
                detailList.add(repayDetail);
                orderNoMap.put(repayDetail.getOrderNo(), detailList);
            }
            for (Map.Entry<String, List<PlanRepayDetail>> entry : orderNoMap.entrySet()) {
                String orderNo = entry.getKey();

                //如果是主动还款则不推送,仅仅更新订单为结清状态
                if (RepayWay.MANUAL_REPAY == request.getRepayWay() && Objects.nonNull(repayOrder)) {
                    logger.info("MANUAL_REPAY skip by repayApplyNo {}", request.getRepayApplyNo());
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
                    VivoRepayQueryResponse vivoRepayQueryResponse = this.convertRepayQueryResponse(lendOrder, request, entry.getValue());

                    //推送还款结果
                    logger.info("callback vivo deduct success by repayApplyNo {}", request.getRepayApplyNo());
                    repayResultNotify(channel,vivoRepayQueryResponse);
                }
            }

        } else {
            if (RepayWay.MANUAL_REPAY.equals(request.getRepayWay())) {
                logger.info("MANUAL_REPAY skip by repayApplyNo {}", request.getRepayApplyNo());
                return (RabbitMqProcessResponse) convertToDto(null);
            }
            if (!RepayStatus.FAILURE.equals(request.getStatus())) {
                logger.info("RepayStatus not FAILURE skip by repayApplyNo {}", request.getRepayApplyNo());
                return (RabbitMqProcessResponse) convertToDto(null);
            }
            logger.info("callback vivo deduct fail by repayApplyNo {}", request.getRepayApplyNo());
            if (!RepayWay.MANUAL_REPAY.equals(request.getRepayWay()) && RepayStatus.FAILURE.equals(request.getStatus())) {
                final List<PlanRepayEnhanceDetail> repayEnhanceDetailList = request.getRepayEnhanceDetailList();
                if (CollectionUtils.isNotEmpty(repayEnhanceDetailList)) {
                    final Map<String, List<PlanRepayEnhanceDetail>> repayEnhanceDetailMap = repayEnhanceDetailList.stream().collect(Collectors.groupingBy(PlanRepayEnhanceDetail::getOrderNo));
                    repayEnhanceDetailMap.forEach((orderNo, planRepayEnhanceDetails) -> {
                        LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(orderNo, channel);
                        if (lendOrder != null) {
                            VivoRepayQueryResponse vivoRepayQueryResponse = this.convertFailRepayQueryResponse(lendOrder, request,planRepayEnhanceDetails);
                            //推送还款结果
                            repayResultNotify(channel,vivoRepayQueryResponse);
                        }
                    });
                }
            }
        }
        return (RabbitMqProcessResponse) convertToDto(null);

    }

    private void repayResultNotify(String channel,VivoRepayQueryResponse vivoRepayQueryResponse){
        VivoRequestBody requestBody = VivoRequestBody.builder().data(vivoRepayQueryResponse).build();
        VivoNotifOutDTO notifOut = commonService.egressPost(channel, "repayResultNotify", requestBody, VivoNotifOutDTO.class);
        if (notifOut.getBizContent() == null || !notifOut.getBizContent().equals("Y")) {
            throw new ServiceException(new RuntimeException(notifOut.getErrorMsg()));
        }
    }

    public VivoRepayQueryResponse convertRepayQueryResponse(LendOrder lendOrder, RepayApplyResultMsg request, List<PlanRepayDetail> repayDetails) {
        VivoRepayQueryResponse vivoResponse = new VivoRepayQueryResponse();
        vivoResponse.setOpenId(lendOrder.getCuid());
        vivoResponse.setPartnerBusinessTime(DateUtil.convert2Str(request.getFinishedTime(), DateUtil.SIMPLE_DATE_TIME_FORMAT));
        VivoRepayQueryResponse.RepaymentResult repaymentResult = new VivoRepayQueryResponse.RepaymentResult();
        vivoResponse.setRepaymentResult(repaymentResult);
        repaymentResult.setPartnerRepayRefNo(request.getBizSerial());
        repaymentResult.setRepayRefNo(null);
        repaymentResult.setPartnerBusinessTime(DateUtil.convert2Str(request.getFinishedTime(), DateUtil.SIMPLE_DATE_TIME_FORMAT));
        repaymentResult.setRepaymentType(request.getRepayWay() == RepayWay.AUTO_DEDUCT || request.getRepayWay() == RepayWay.MANUAL_DEDUCT ? "01" : "02");
        repaymentResult.setTransStatus("00");
        repaymentResult.setResultDetail("99");
        repaymentResult.setFailReason(StringUtils.substring(request.getMessage(), 0, 128));
        //获取默认卡片
        UserInfo userInfo = userService.queryByCuidAndChannel(lendOrder.getCuid(), HttpReqContextLocal.getChannel());
        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNo(lendOrder.getCuid(), HttpReqContextLocal.getChannel(), userInfo.getDefaultRepayCard());
        String cardNo = bindCard.getBankCardNo();
        // 获取真实还款卡
        final List<PayResultItem> payResultItemList = request.getPayResultItemList();
        if (CollectionUtils.isNotEmpty(payResultItemList)) {
            cardNo = payResultItemList.stream()
                    .filter(payResultItem -> payResultItem.getPayType() != null && PayType.isCard(payResultItem.getPayType()))
                    .findFirst()
                    .map(PayResultItem::getPayInstrumentNo)
                    .orElse(bindCard.getBankCardNo());
        }
        repaymentResult.setBankCardId(cardNo);
        List<VivoRepayQueryResponse.RepaymentResultDetail> repaymentLogResult = new ArrayList<>();
        repaymentResult.setRepaymentLogResult(repaymentLogResult);

        //入账列表
        List<String> stages = request.getRepayDetailList().stream().map(PlanRepayDetail::getStagePlanNo).collect(Collectors.toList());
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());
        HttpReqContextLocal.get().getArguments().put("serviceDataOrderPlan", orderInfoResp);
        List<OrderPlanResp> planRespList = orderInfoResp.getPlans()
                .stream()
                .filter(plan -> stages.contains(plan.getStagePlanNo())).collect(Collectors.toList());
        logger.info("本次还款包含的分期为：{}", JSON.toJSONString(planRespList));
        int amount = 0;
        int principal = 0;
        int fee = 0;
        int warrantyFee = 0;
        int interest = 0;
        int lateFee = 0;
        int prepaymentFee = 0;
        //遍历还款的具体期数，累加计算本次还款的金额数据
        if (CollectionUtils.isNotEmpty(planRespList)) {
            for (PlanRepayDetail plan : repayDetails) {
                amount += plan.getRepayAmount();
                principal += plan.getPrinciple();
                fee += plan.getFee();
                warrantyFee += plan.getWarrantyFee();
                interest += plan.getInterest();
                lateFee += plan.getLateFee();
                prepaymentFee += plan.getEarlySettleFee();
            }
        }


        repaymentResult.setActualPayTotalAmt(amount);
        repaymentResult.setActualPayPrincipalAmt(principal);
        repaymentResult.setActualPayInteAmt(fee);
        repaymentResult.setActualPayFineAmt(interest + lateFee);
        repaymentResult.setActualPayPrepay(prepaymentFee);
        repaymentResult.setActualPayOtherAmt(warrantyFee);
        //查询和回调还款结果中的明细repaymentLogResult如果是结清需要合并
        //提取非提前结清订单列表
        List<OrderPlanResp> notPreyPayList = planRespList
                .stream()
                .filter(plan -> !(plan.getRepaidAt() != null && plan.getRepaidAt().before(plan.getRepaymentDate())))
                .collect(Collectors.toList());
        for (OrderPlanResp orderPlanResp : notPreyPayList) {
            VivoRepayQueryResponse.RepaymentResultDetail repaymentResultDetail = new VivoRepayQueryResponse.RepaymentResultDetail();
            PlanRepayDetail planRepayDetail = repayDetails.stream().filter(planRepayDetail1 -> orderPlanResp.getStagePlanNo().equals(planRepayDetail1.getStagePlanNo())).findFirst().get();
            repaymentResultDetail.setTransRefNo(lendOrder.getSerial());
            repaymentResultDetail.setInstallCnt(orderPlanResp.getStageNo());
            OrderPlanResp lastPlan = orderInfoResp.getPlans().get(orderInfoResp.getPlans().size() - 1);
            repaymentResultDetail.setOrderStatus(lastPlan.getRepaidAt() != null && lastPlan.getRepaidAt().before(lastPlan.getRepaymentDate()) ? "06" : convertOrderStatus(orderInfoResp.getLendStatus()));
            repaymentResultDetail.setPlanStatus(repaymentResultDetail.convertPlanStatus(orderPlanResp));
            repaymentResultDetail.setTransCode(orderPlanResp.getRepaidAt() != null && orderPlanResp.getRepaidAt().before(orderPlanResp.getRepaymentDate()) ? "01" : (!"M0".equals(orderPlanResp.getExceedStatus()) ? "03" : "00"));
            repaymentResultDetail.setActualPayAmt(planRepayDetail.getRepayAmount());
            repaymentResultDetail.setActualPayPrincipalAmt(planRepayDetail.getPrinciple());
            repaymentResultDetail.setActualPayInteAmt(planRepayDetail.getFee());
            repaymentResultDetail.setActualPayFineAmt(planRepayDetail.getInterest() + planRepayDetail.getLateFee());
            repaymentResultDetail.setActualPayPrepayFee(planRepayDetail.getEarlySettleFee());
            repaymentResultDetail.setActualPayOtherAmt(planRepayDetail.getWarrantyFee());
            repaymentLogResult.add(repaymentResultDetail);
        }

        //提取提前结清订单列表
        List<OrderPlanResp> preyPayList = planRespList
                .stream()
                .filter(plan -> plan.getRepaidAt() != null && plan.getRepaidAt().before(plan.getRepaymentDate()))
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(preyPayList)) {
            VivoRepayQueryResponse.RepaymentResultDetail repaymentResultDetail = new VivoRepayQueryResponse.RepaymentResultDetail();
            for (OrderPlanResp orderPlanResp : preyPayList) {
                PlanRepayDetail planRepayDetail = repayDetails.stream().filter(planRepayDetail1 -> orderPlanResp.getStagePlanNo().equals(planRepayDetail1.getStagePlanNo())).findFirst().get();
                repaymentResultDetail.setTransRefNo(lendOrder.getSerial());
                repaymentResultDetail.setInstallCnt(preyPayList.get(0).getStageNo());
                OrderPlanResp lastPlan = orderInfoResp.getPlans().get(orderInfoResp.getPlans().size() - 1);
                repaymentResultDetail.setOrderStatus(lastPlan.getRepaidAt() != null && lastPlan.getRepaidAt().before(lastPlan.getRepaymentDate()) ? "06" : convertOrderStatus(orderInfoResp.getLendStatus()));
                repaymentResultDetail.setPlanStatus(repaymentResultDetail.convertPlanStatus(orderPlanResp));
                repaymentResultDetail.setTransCode(orderPlanResp.getRepaidAt() != null && orderPlanResp.getRepaidAt().before(orderPlanResp.getRepaymentDate()) ? "01" : (!"M0".equals(orderPlanResp.getExceedStatus()) ? "03" : "00"));
                repaymentResultDetail.setActualPayAmt(repaymentResultDetail.getActualPayAmt() + planRepayDetail.getRepayAmount());
                repaymentResultDetail.setActualPayPrincipalAmt(repaymentResultDetail.getActualPayPrincipalAmt() + planRepayDetail.getPrinciple());
                repaymentResultDetail.setActualPayInteAmt(repaymentResultDetail.getActualPayInteAmt() + planRepayDetail.getFee());
                repaymentResultDetail.setActualPayFineAmt(repaymentResultDetail.getActualPayFineAmt() + planRepayDetail.getInterest() + planRepayDetail.getLateFee());
                repaymentResultDetail.setActualPayPrepayFee(repaymentResultDetail.getActualPayPrepayFee() + planRepayDetail.getEarlySettleFee());
                repaymentResultDetail.setActualPayOtherAmt(repaymentResultDetail.getActualPayOtherAmt() + planRepayDetail.getWarrantyFee());
            }
            repaymentLogResult.add(repaymentResultDetail);
        }

        return vivoResponse;
    }

    /**
     * 批扣或线下还款失败场景响应映射
     *
     * @param lendOrder
     * @param request
     * @return
     */
    public VivoRepayQueryResponse convertFailRepayQueryResponse(LendOrder lendOrder, RepayApplyResultMsg request,List<PlanRepayEnhanceDetail> planRepayEnhanceDetails) {
        VivoRepayQueryResponse vivoResponse = new VivoRepayQueryResponse();
        vivoResponse.setOpenId(lendOrder.getCuid());
        vivoResponse.setPartnerBusinessTime(DateUtil.convert2Str(request.getFinishedTime(), DateUtil.SIMPLE_DATE_TIME_FORMAT));
        VivoRepayQueryResponse.RepaymentResult repaymentResult = new VivoRepayQueryResponse.RepaymentResult();
        vivoResponse.setRepaymentResult(repaymentResult);
        repaymentResult.setPartnerRepayRefNo(request.getBizSerial());
        repaymentResult.setPartnerBusinessTime(DateUtil.convert2Str(request.getFinishedTime(), DateUtil.SIMPLE_DATE_TIME_FORMAT));
        repaymentResult.setRepaymentType(request.getRepayWay() == RepayWay.AUTO_DEDUCT || request.getRepayWay() == RepayWay.MANUAL_DEDUCT ? "01" : "02");
        repaymentResult.setTransStatus("02");
        repaymentResult.setResultDetail("99");
        repaymentResult.setFailReason(StringUtils.substring(request.getMessage(), 0, 128));
        // 获取默认还款卡
        UserInfo userInfo = userService.queryByCuidAndChannel(lendOrder.getCuid(), HttpReqContextLocal.getChannel());
        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNo(lendOrder.getCuid(), HttpReqContextLocal.getChannel(), userInfo.getDefaultRepayCard());
        String cardNo = bindCard.getBankCardNo();
        // 获取真实还款卡
        final List<PayResultItem> payResultItemList = request.getPayResultItemList();
        if (CollectionUtils.isNotEmpty(payResultItemList)) {
            cardNo = payResultItemList.stream()
                    .filter(payResultItem -> payResultItem.getPayType() != null && PayType.isCard(payResultItem.getPayType()))
                    .findFirst()
                    .map(PayResultItem::getPayInstrumentNo)
                    .orElse(bindCard.getBankCardNo());
        }
        repaymentResult.setBankCardId(cardNo);
        repaymentResult.setActualPayTotalAmt(0);
        repaymentResult.setActualPayPrincipalAmt(0);
        repaymentResult.setActualPayInteAmt(0);
        repaymentResult.setActualPayFineAmt(0);
        repaymentResult.setActualPayPrepay(0);
        repaymentResult.setActualPayOtherAmt(0);
        repaymentResult.setActualPayFee(0);
        repaymentResult.setOverpayment(0);

        List<VivoRepayQueryResponse.RepaymentResultDetail> repaymentLogResult = Lists.newArrayList();

        //根据订单号获取还款计划信息
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());

        //按分期号转为map
        Map<String, OrderPlanResp> planInfoMap = orderInfoResp.getPlans().stream().collect(Collectors.toMap(OrderPlanResp::getStagePlanNo, Function.identity()));

        //获取最后一个分期，按分期号倒排，取第一条
        OrderPlanResp lastPlan = orderInfoResp.getPlans().stream()
                .sorted(Comparator.comparing(OrderPlanResp::getStageNo).reversed())
                .collect(Collectors.toList()).get(0);

        for (PlanRepayEnhanceDetail planRepayEnhanceDetail : planRepayEnhanceDetails) {
            if(planRepayEnhanceDetail.getOrderNo().equals(lendOrder.getOrderNo())){
                VivoRepayQueryResponse.RepaymentResultDetail repaymentResultDetail = new VivoRepayQueryResponse.RepaymentResultDetail();
                repaymentResultDetail.setTransRefNo(lendOrder.getSerial());
                repaymentResultDetail.setInstallCnt(planRepayEnhanceDetail.getStage());

                //获取当前分期
                OrderPlanResp orderPlanResp = planInfoMap.get(planRepayEnhanceDetail.getStagePlanNo());

                repaymentResultDetail.setOrderStatus(orderStatus(lastPlan,orderInfoResp));
                repaymentResultDetail.setPlanStatus(repaymentResultDetail.convertPlanStatus(orderPlanResp));
                repaymentResultDetail.setTransCode(transCode(orderPlanResp,request));

                repaymentResultDetail.setActualPayAmt(planRepayEnhanceDetail.getRepaymentAmount());
                repaymentResultDetail.setActualPayPrincipalAmt(planRepayEnhanceDetail.getRepaymentPrincipal());
                repaymentResultDetail.setActualPayInteAmt(planRepayEnhanceDetail.getRepaymentFee());
                repaymentResultDetail.setActualPayFineAmt(amountAdd(planRepayEnhanceDetail.getRepaymentInterest(),planRepayEnhanceDetail.getRepaymentLateFee()));
                repaymentResultDetail.setActualPayPrepayFee(planRepayEnhanceDetail.getRepaymentEarlySettleFee());
                repaymentResultDetail.setActualPayOtherAmt(planRepayEnhanceDetail.getRepaymentWarrantyFee());
                repaymentLogResult.add(repaymentResultDetail);
            }
        }

        repaymentResult.setRepaymentLogResult(repaymentLogResult);
        return vivoResponse;
    }

    private Integer amountAdd(Integer... amounts){
        return Arrays.stream(amounts).mapToInt(amount -> Objects.nonNull(amount)?amount:0).sum();
    }

    /**
     * 还款交易类型：
     * 00：正常还款
     * 01：提前还款
     * 02：提前结清
     * 03：逾期还款
     * 04：其他
     * @param currentPlan 当前分期
     * @param request 还款结果消息
     * @return 还款交易类型
     */
    private String transCode(OrderPlanResp currentPlan,RepayApplyResultMsg request){
        if(request.getFinishedTime().before(currentPlan.getRepaymentDate())){
            return "01";
        }
        if(!"M0".equals(currentPlan.getExceedStatus())){
            return "03";
        }
        return "00";
    }

    /**
     * 借据状态
     * 00	已受理待放款
     * 01	放款失败
     * 02	作废
     * 03	已放款未还清
     * 04	逾期
     * 05	已还清
     * 06	提前结清
     * @param lastPlan 最后一个分期
     * @param orderInfoResp 订单信息
     * @return 借据状态
     */
    private String orderStatus(OrderPlanResp lastPlan,OrderInfoResp orderInfoResp){
        return lastPlan.getRepaidAt() != null && lastPlan.getRepaidAt().before(lastPlan.getRepaymentDate()) ?
                "06" : convertOrderStatus(orderInfoResp.getLendStatus());
    }


    private String convertOrderStatus(String lendStatus) {
        switch (lendStatus) {
            case "LENDING":
            case "THIRD_PAYING":
                return "03";
            case "PAY_OFF":
                return "05";
            case "EXCEED":
            case "WRITING_OFF":
            case "WRITE_OFF":
            case "SOLD":
                return "04";
            default:
                return null;
        }
    }

    private String convertPlanStatus(String lendStatus, String exceedStatus) {
        switch (lendStatus) {
            case "LENDING":
            case "THIRD_PAYING":
                if ("M0".equals(exceedStatus)) {
                    return "00";
                } else {
                    return "05";
                }
            case "PAY_OFF":
                return "03";
            case "WRITING_OFF":
            case "WRITE_OFF":
            case "SOLD":
                return "05";
            default:
                return null;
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
