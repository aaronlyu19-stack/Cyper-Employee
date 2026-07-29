package cn.caijiajia.channelcore.difference.jingdong.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.conver.JingdongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRepaymentPlan;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongRepayQueryRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongRepayQueryResponse;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.difference.jingdong.service.JingdongStagePlanService;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;


@HttpHandlerConvertor(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "repayQuery")
public class JingdongRepayQueryConvert extends JingdongGroovyHttpConvertor {

    @Resource
    private IRepayBasicService repayBasicService;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Autowired
    private JingdongStagePlanService jingdongStagePlanService;

    @Override
    public Request convertorToRequest(Object obj) {
        JingdongRepayQueryRequest jingdongRepayQueryRequest = JSON.parseObject(obj.toString(), JingdongRepayQueryRequest.class);
        ValidateUtil.validate(jingdongRepayQueryRequest);
        String channel = HttpReqContextLocal.getChannel();
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(jingdongRepayQueryRequest.getRepaymentNo(), channel);

        if (repayOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getMsg());
        }
        RepayQueryRequest repayQueryRequest = RepayQueryRequest.builder().userId(repayOrder.getCuid()).repaymentId(repayOrder.getSerial()).build();
        return repayQueryRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayQueryResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }

        RepayQueryResponse repayQueryResponse = (RepayQueryResponse) obj;
        String channel = HttpReqContextLocal.getChannel();
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(repayQueryResponse.getRepaymentId(), channel);
        LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(repayOrder.getOrderNo(), channel);
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(repayOrder.getOrderNo()).build());
        JingdongRepayQueryResponse jingdongRepayQueryResponse = JingdongRepayQueryResponse.builder().build();
        jingdongRepayQueryResponse.setBizCode(RespJingdongSysCode.SUCCESS.getCode());
        jingdongRepayQueryResponse.setBizMsg(RespJingdongSysCode.SUCCESS.getMsg());
        jingdongRepayQueryResponse.setMhtRepaymentNo(repayQueryResponse.getInnerSerial());
        jingdongRepayQueryResponse.setPaymentNo(repayQueryResponse.getThirdOrderNo());
        jingdongRepayQueryResponse.setRepaymentNo(repayQueryResponse.getRepaymentId());
        jingdongRepayQueryResponse.setRepaymentDealTime(DateUtil.convertSimpleTimeString(repayOrder.getUpdatedAt()));
        jingdongRepayQueryResponse.setRepaymentAmount(repayQueryResponse.getAmount());
        if (RespChannelCoreCode.STATUS_P.getCode().equals(repayQueryResponse.getResult())) {
            jingdongRepayQueryResponse.setRepaymentDealStatus("PROCESSING");
        } else if (RespChannelCoreCode.STATUS_S.getCode().equals(repayQueryResponse.getResult())) {
            jingdongRepayQueryResponse.setRepaymentDealStatus("SUCCESS");
        } else {
            jingdongRepayQueryResponse.setRepaymentDealStatus("FAILURE");
            jingdongRepayQueryResponse.setBizCode(RespJingdongSysCode.INV40011.getCode());
            jingdongRepayQueryResponse.setBizMsg(repayQueryResponse.getReasonMsg());
        }
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(lendOrder.getUid()
                , lendOrder.getChannel());
        jingdongRepayQueryResponse.setLoanTotalAmount(queryCreditResponse.getLimit());
        jingdongRepayQueryResponse.setLoanSurplusAmount(queryCreditResponse.getMaxAmount());
        jingdongRepayQueryResponse.setIsRepaymentSettle("PAY_OFF".equals(orderInfoResp.getLendStatus()) ? "1" : "0");

        //获取还款计划
        JSONArray stages = JSONArray.parseArray(repayOrder.getStages());
        List<OrderPlanResp> planRespList = orderInfoResp.getPlans()
                .stream()
                .filter(plan -> stages.contains(plan.getStageNo())).collect(Collectors.toList());
        logger.info("本次还款包含的分期为：{}", JSON.toJSON(planRespList));
        //期数用逗号分隔
        List<String> stageNos = planRespList.stream().map(plan -> {
            return String.valueOf(plan.getStageNo());
        }).collect(Collectors.toList());
        jingdongRepayQueryResponse.setRepaymentPeriod(String.join(",", stageNos));
        //剩余总还款金额
        List<OrderPlanResp> notPayOffList = orderInfoResp.getPlans()
                .stream()
                .filter(plan -> !"PAY_OFF".equals(plan.getLendStatus())).collect(Collectors.toList());
        jingdongRepayQueryResponse.setSurplusRepaymentAmount(0);
        if (CollectionUtils.isNotEmpty(notPayOffList)) {
            notPayOffList.stream().forEach(notPayOff -> {
                jingdongRepayQueryResponse.setSurplusRepaymentAmount(jingdongRepayQueryResponse.getSurplusRepaymentAmount() + notPayOff.getLeftAmount());
            });
        }

        List<JingdongRepaymentPlan> repaymentPlanList = new ArrayList<>();
        jingdongRepayQueryResponse.setRepaymentPlanList(repaymentPlanList);
        //遍历所有的还款计划
        if (CollectionUtils.isNotEmpty(orderInfoResp.getPlans())) {
            for (OrderPlanResp planResp : orderInfoResp.getPlans()) {
                JingdongRepaymentPlan jingdongRepaymentPlan = new JingdongRepaymentPlan();
                Integer overdueDays = DateUtil.getDiffDays(planResp.getRepaymentDate(), DateUtil.getNewDate());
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
                jingdongRepaymentPlan.setRepaymentRealTime(planResp.getRepaidAt() != null ? DateUtil.convertSimpleTimeString(planResp.getRepaidAt()) : null);
                jingdongRepaymentPlan.setRepaymentRealAmount(planResp.getAmount() - planResp.getLeftAmount());
                jingdongRepaymentPlan.setPrincipalRealAmount(planResp.getPrincipal() - planResp.getLeftPrincipal());
                jingdongRepaymentPlan.setInterestRealAmount(planResp.getFee() - planResp.getLeftFee());
                jingdongRepaymentPlan.setPoundageRealAmount(0);
                jingdongRepaymentPlan.setRealLiquidatedDamages(planResp.getWarrantyFee() - planResp.getLeftWarrantyFee());
                jingdongRepaymentPlan.setPunishRealAmount(planResp.getLateFee() + planResp.getInterest() - planResp.getLeftLateFee() - planResp.getLeftInterest());
                jingdongRepaymentPlan.setRealGuaranteeAmt(planResp.getWarrantyFee() - planResp.getLeftWarrantyFee());
                jingdongRepaymentPlan.setOverdueDays("OVERDUE".equals(jingdongRepaymentPlan.getPaymentStatus()) ? String.valueOf(overdueDays) : "0");
                jingdongRepaymentPlan.setAmount(planResp.getAmount());
                repaymentPlanList.add(jingdongRepaymentPlan);
            }
        }

        return jingdongRepayQueryResponse;
    }

}
