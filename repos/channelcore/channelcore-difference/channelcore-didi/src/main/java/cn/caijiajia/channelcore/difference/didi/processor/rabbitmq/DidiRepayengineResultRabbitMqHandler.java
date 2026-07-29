package cn.caijiajia.channelcore.difference.didi.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.entity.mqdto.DidiNotiOutDTO;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.repay.AmountInfo;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.repay.DidiRepayResultNotifyBo;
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
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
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

@RabbitMqHandler(routeName = DidiSystemConstant.RouteName_Code, routeKey = "channelcore.queue.order.repayResult", describe = "【消息】滴滴入账结果消息")
public class DidiRepayengineResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {
    @Resource
    private IUserService userService;
    @Resource
    private IRepayBasicService repayBasicService;
    @Resource
    private CommonService commonService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public void verifyParameter(RepayApplyResultMsg request) throws BizException {
        if (CollectionUtils.isEmpty(request.getRepayDetailList())) {
            logger.warn("不存在还款入账明细列表，无需处理....");
            throw new BizException("不存在还款入账明细列表，无需处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(RepayApplyResultMsg request) throws ServiceException {
        logger.info("滴滴接收入账结果结果消息 : {}", JSON.toJSON(request));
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
                    DidiRepayResultNotifyBo didiRepayResultNotifyBo = DidiRepayResultNotifyBo.builder().build();
                    //防止滴滴入账失败，一笔批扣包含多笔订单组合流水号
                    didiRepayResultNotifyBo.setRepayOrderId(request.getBizSerial() + orderNo);
                    didiRepayResultNotifyBo.setLoanOrderId(lendOrder.getSerial());
                    didiRepayResultNotifyBo.setPayType(2);
                    didiRepayResultNotifyBo.setPayChannel(2);
                    UserInfo userInfo = userService.queryByUid(request.getUid());
                    didiRepayResultNotifyBo.setPayChannelAccountId(userInfo.getDefaultRepayCard());
                    //获取还款计划
                    List<String> stages = request.getRepayDetailList().stream().map(PlanRepayDetail::getStagePlanNo).collect(Collectors.toList());

                    List<OrderPlanResp> planRespList = orderInfoResp.getPlans()
                            .stream()
                            .filter(plan -> stages.contains(plan.getStagePlanNo())).collect(Collectors.toList());
                    logger.info("本次还款包含的分期为：{}", JSON.toJSON(planRespList));
                    List<Integer> loanNumbers = planRespList.stream().map(OrderPlanResp::getStageNo).collect(Collectors.toList());

                    didiRepayResultNotifyBo.setLoanNumbers(JSON.toJSONString(loanNumbers).replace("[", "").replace("]", ""));
                    didiRepayResultNotifyBo.setRepayTime(DateUtil.convertStandardString(request.getFinishedTime()));
                    didiRepayResultNotifyBo.setCutPeriodFlag(0);
                    didiRepayResultNotifyBo.setStatus(1);

                    didiRepayResultNotifyBo.setTranDate(DateUtil.formatDate(request.getFinishedTime(), DateUtil.STANDARD_DATE_FORMAT));
                    didiRepayResultNotifyBo.setTranSerNum(request.getBizSerial());
                    List<DidiRepayResultNotifyBo.RepayDetail> repayDetails = new ArrayList<>();
                    didiRepayResultNotifyBo.setRepayDetails(repayDetails);
                    AmountInfo totalAmountInfo = new AmountInfo();
                    //获取还款计划
                    for (OrderPlanResp plan : planRespList) {
                        DidiRepayResultNotifyBo.RepayDetail detail = new DidiRepayResultNotifyBo.RepayDetail();
                        //金额以入账金额为准
                        PlanRepayDetail repayDetail = repayDetailList.stream().filter(repayDetailTemp -> plan.getStagePlanNo().equals(repayDetailTemp.getStagePlanNo())).findFirst().get();
                        detail.setLoanNumber(plan.getStageNo());
                        detail.setRepayAmountInfo(
                                AmountInfo.builder()
                                        .totalAmount(repayDetail.getRepayAmount())
                                        .principal(repayDetail.getPrinciple())
                                        .interest(repayDetail.getFee())
                                        .principalPenalty(repayDetail.getLateFee() + repayDetail.getInterest())
                                        .guaranteeFee(repayDetail.getWarrantyFee())
                                        .advanceClearFee(repayDetail.getEarlySettleFee())
                                        .build()

                        );
                        totalAmountInfo.setTotalAmount(totalAmountInfo.getTotalAmount() + repayDetail.getRepayAmount());
                        totalAmountInfo.setPrincipal(totalAmountInfo.getPrincipal() + repayDetail.getPrinciple());
                        totalAmountInfo.setInterest(totalAmountInfo.getInterest() + repayDetail.getFee());
                        totalAmountInfo.setPrincipalPenalty(totalAmountInfo.getPrincipalPenalty() + repayDetail.getLateFee() + repayDetail.getInterest());
                        totalAmountInfo.setGuaranteeFee(totalAmountInfo.getGuaranteeFee() + repayDetail.getWarrantyFee());
                        totalAmountInfo.setAdvanceClearFee(totalAmountInfo.getAdvanceClearFee() + repayDetail.getEarlySettleFee());
                        detail.setPayPenalty(Long.valueOf(repayDetail.getLateFee() + repayDetail.getInterest()));
                        detail.setPaidOff("PAY_OFF".equals(plan.getLendStatus()) ? 2 : 1);
                        repayDetails.add(detail);
                    }
                    didiRepayResultNotifyBo.setTotalRepayAmountInfo(totalAmountInfo);
                    //推送还款结果
                    DidiNotiOutDTO notifOut = commonService.egressPost(channel, "repayPlanNotify", didiRepayResultNotifyBo, DidiNotiOutDTO.class);
                    if (notifOut == null || 10000 != notifOut.getErrorCode()) {
                        throw new ServiceException(new RuntimeException(notifOut.getErrorMsg()));
                    }
                }

            }

        }
        return (RabbitMqProcessResponse) convertToDto(null);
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
