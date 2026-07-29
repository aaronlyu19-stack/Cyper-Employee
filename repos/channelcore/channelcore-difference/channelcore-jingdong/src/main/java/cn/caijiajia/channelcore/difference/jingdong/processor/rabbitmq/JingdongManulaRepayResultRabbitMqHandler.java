package cn.caijiajia.channelcore.difference.jingdong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.entity.mqdto.JingdongRepayengineResultNotifyBo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRepaymentPlan;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.ManualRepayResultInfoRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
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
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.repayengine.common.vo.StagePlanVo;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@RabbitMqHandler(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "channelcore.queue.manual.repayResult", describe = "【消息】京东主动还款入账消息")
public class JingdongManulaRepayResultRabbitMqHandler extends AbsRabbitmqHandlerService<ManualRepayResultInfoRabbitMqRequest, RabbitMqProcessResponse> {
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
    @Resource
    private ICreditQueryService creditQueryService;

    @Override
    public void verifyParameter(ManualRepayResultInfoRabbitMqRequest request) throws BizException {
        if (CollectionUtils.isEmpty(request.getRepayDetailList())) {
            logger.warn("不存在还款入账明细列表，无需处理....");
            throw new BizException("不存在还款入账明细列表，无需处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(ManualRepayResultInfoRabbitMqRequest request) throws ServiceException {
        logger.info("京东接收主动还款入账消息 : {}", JSON.toJSON(request));
        //仅仅获取还款入账明细列表
        String channel = HttpReqContextLocal.getChannel();
        List<StagePlanVo> repayDetailList = request.getRepayDetailList();
        Set<String> orderNoMap = new HashSet();
        if (CollectionUtils.isNotEmpty(repayDetailList)) {
            for (StagePlanVo repayDetail : repayDetailList) {
                orderNoMap.add(repayDetail.getOrderNo());
            }
            Iterator<String> iterator = orderNoMap.iterator();
            while (iterator.hasNext()) {
                String orderNo = iterator.next();
                LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(orderNo, channel);
                if (lendOrder == null) {
                    logger.warn("{}非本渠道入账订单，忽略", orderNo);
                    continue;
                }
                //根据订单号获取还款计划信息
                OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(orderNo).build());
                String uid = orderInfoResp.getUid();
                UserInfo userInfo = userService.queryByUid(uid);
                if (orderInfoResp != null) {
                    JingdongRepayengineResultNotifyBo requestBody = this.convertRepayengineResultResponse(orderInfoResp, lendOrder, request);
                    //推送还款结果
                    JingdongResponseBody notifOut = commonService.egressPost(channel, "repayPlanNotify",
                            requestBody, JingdongResponseBody.class);
                    if (notifOut.getBizInfo() == null || ! RespJingdongSysCode.SUCCESS.getCode().equals(notifOut.getBizInfo().getBizCode())) {
                        throw new ServiceException(new RuntimeException(notifOut.getBizInfo().getBizMsg()));
                    }
                }

            }

        }
        return (RabbitMqProcessResponse) convertToDto(null);

    }

    private JingdongRepayengineResultNotifyBo convertRepayengineResultResponse(OrderInfoResp orderInfoResp, LendOrder lendOrder, ManualRepayResultInfoRabbitMqRequest request) {
        JingdongRepayengineResultNotifyBo jingdongRepayengineResultResponse = JingdongRepayengineResultNotifyBo.builder().build();
        jingdongRepayengineResultResponse.setBizCode(RespJingdongSysCode.SUCCESS.getCode());
        jingdongRepayengineResultResponse.setBizMsg(RespJingdongSysCode.SUCCESS.getMsg());
        jingdongRepayengineResultResponse.setMhtRepaymentNo(request.getBizSerial());
        jingdongRepayengineResultResponse.setPaymentNo(lendOrder.getSerial());
        jingdongRepayengineResultResponse.setRepaymentDealTime(DateUtil.convertSimpleTimeString(request.getUpdateAt()));
        jingdongRepayengineResultResponse.setRepaymentDealStatus("SUCCESS");
        jingdongRepayengineResultResponse.setRepaymentAmount(request.getSuccessAmount());
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(lendOrder.getUid()
                , lendOrder.getChannel());
        jingdongRepayengineResultResponse.setLoanTotalAmount(queryCreditResponse.getLimit());
        jingdongRepayengineResultResponse.setLoanSurplusAmount(queryCreditResponse.getMaxAmount());
        jingdongRepayengineResultResponse.setIsRepaymentSettle("PAY_OFF".equals(orderInfoResp.getLendStatus()) ? "1" : "0");
        jingdongRepayengineResultResponse.setRepaymentNo(request.getThirdRepaymentNo());
        //获取还款计划
        List<String> stages = request.getRepayDetailList().stream().map(StagePlanVo::getStagePlanNo).collect(Collectors.toList());
        List<OrderPlanResp> planRespList = orderInfoResp.getPlans()
                .stream()
                .filter(plan -> stages.contains(plan.getStagePlanNo())).collect(Collectors.toList());
        logger.info("本次还款包含的分期为：{}", JSON.toJSON(planRespList));
        //期数用逗号分隔
        List<String> stageNos = planRespList.stream().map(plan -> {
            return String.valueOf(plan.getStageNo());
        }).collect(Collectors.toList());
        jingdongRepayengineResultResponse.setRepaymentPeriod(String.join(",", stageNos));
        //剩余总还款金额
        List<OrderPlanResp> notPayOffList = orderInfoResp.getPlans()
                .stream()
                .filter(plan -> !"PAY_OFF".equals(plan.getLendStatus())).collect(Collectors.toList());
        jingdongRepayengineResultResponse.setSurplusRepaymentAmount(0);
        if (CollectionUtils.isNotEmpty(notPayOffList)) {
            notPayOffList.stream().forEach(notPayOff -> {
                jingdongRepayengineResultResponse.setSurplusRepaymentAmount(jingdongRepayengineResultResponse.getSurplusRepaymentAmount() + notPayOff.getLeftAmount());
            });
        }

        List<JingdongRepaymentPlan> repaymentPlanList = new ArrayList<>();
        jingdongRepayengineResultResponse.setRepaymentPlanList(repaymentPlanList);
        //遍历所有的还款计划
        if (CollectionUtils.isNotEmpty(orderInfoResp.getPlans())) {
            for (OrderPlanResp planResp : orderInfoResp.getPlans()) {
                Integer overdueDays=DateUtil.getDiffDays(planResp.getRepaymentDate(),DateUtil.getNewDate());
                JingdongRepaymentPlan jingdongRepaymentPlan = new JingdongRepaymentPlan();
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
                jingdongRepaymentPlan.setPaymentStatus(convertPlanStatus(planResp));
                jingdongRepaymentPlan.setRepaymentRealTime(planResp.getRepaidAt() != null ? DateUtil.convertSimpleTimeString(planResp.getRepaidAt()) : null);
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

    private String convertPlanStatus(OrderPlanResp planResp) {
        if (!"PAY_OFF".equals(planResp.getLendStatus()) && "M0".equals(planResp.getExceedStatus())) {
            return "INIT";
        } else if (!"PAY_OFF".equals(planResp.getLendStatus()) && !"M0".equals(planResp.getExceedStatus())) {
            return "OVERDUE";
        } else if (planResp.getLeftAmount() > 0 && planResp.getLeftAmount() < planResp.getAmount()) {
            return "PARTPAY";
        } else if ("PAY_OFF".equals(planResp.getLendStatus())) {
            return "PAID";
        } else {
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
