package cn.caijiajia.channelcore.difference.vivo.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.conver.VivoGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepayTrialReq;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepayTrialRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepayTrialResp;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepayTrialResponse;
import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@HttpHandlerConvertor(routeName = VivoSystemConstant.RouteName_Code, routeKey = "repayTrialOrderInfo")
public class VivoRepayTrialOrderInfoConvert extends VivoGroovyHttpConvertor {
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;

    @Override
    public Request convertorToRequest(Object obj) {
        VivoRepayTrialRequest vivoRepayTrialRequest = JSON.parseObject(obj.toString(), VivoRepayTrialRequest.class);
        ValidateUtil.validate(vivoRepayTrialRequest);
        List<VivoRepayTrialReq.RepayTrialRequestInfo> repayTrialRequestInfos = new ArrayList<>();
        if ("2".equals(vivoRepayTrialRequest.getRepayScene())) {
            //只取第一个借据号
            String channel = HttpReqContextLocal.getChannel();
            String thirdOrderNo = vivoRepayTrialRequest.getTransRefNoList().get(0);
            LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(thirdOrderNo, channel);
            if (lendOrder == null) {
                throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                        ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
            }
            String periodNos = "all";
            VivoRepayTrialReq.RepayTrialRequestInfo repayTrialRequest = VivoRepayTrialReq.RepayTrialRequestInfo.builder()
                    .userId(lendOrder.getCuid())
                    .thirdOrderNo(thirdOrderNo)
                    .periodNos(periodNos)
                    .build();
            repayTrialRequestInfos.add(repayTrialRequest);

        } else {
            for (String thirdOrderNo : vivoRepayTrialRequest.getTransRefNoList()) {
                //查询订单信息
                String channel = HttpReqContextLocal.getChannel();
                LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(thirdOrderNo, channel);
                if (lendOrder == null) {
                    throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                            ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
                }
                //获取还款计划
                OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().serial(thirdOrderNo).channel(channel).build());
                List<OrderPlanResp> orderPlanList = orderInfoResp.getPlans();
                String periodNos = "";
                List<OrderPlanResp> notRepayPlanList = orderPlanList
                        .stream()
                        .filter(plan -> ObjectUtils.notEqual("PAY_OFF", plan.getLendStatus()))
                        .collect(Collectors.toList());

                //如果是正常还款所有期数金额累加
                if (CollectionUtils.isNotEmpty(notRepayPlanList)) {
                    List<String> notPayoffPlansNos = notRepayPlanList
                            .stream()
                            .map(plan -> plan.getStageNo() + "")
                            .collect(Collectors.toList());
                    periodNos = String.join(",", notPayoffPlansNos);
                }

                VivoRepayTrialReq.RepayTrialRequestInfo repayTrialRequest = VivoRepayTrialReq.RepayTrialRequestInfo.builder()
                        .userId(lendOrder.getCuid())
                        .thirdOrderNo(thirdOrderNo)
                        .periodNos(periodNos)
                        .build();
                repayTrialRequestInfos.add(repayTrialRequest);
            }
        }

        log.info("vivo convertorToRequest repayTrialRequestInfos={}", JSONObject.toJSONString(repayTrialRequestInfos));
        return VivoRepayTrialReq.builder()
                .repayTrialRequestInfos(repayTrialRequestInfos)
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        VivoRepayTrialResp response = (VivoRepayTrialResp) obj;
        List<VivoRepayTrialResponse> debtDetail = new ArrayList<>();
        for (VivoRepayTrialResp.RepayTrialResponseInfo repayTrialResponseInfo : response.getRepayTrialResponseInfoList()) {
            log.info("vivo convertToDto repayTrialResponseInfo={}", JSONObject.toJSONString(repayTrialResponseInfo));
            debtDetail.add(this.convertRepayTrialResponse(repayTrialResponseInfo));
        }
        log.info("vivo convertToDto debtDetail={}", JSONObject.toJSONString(debtDetail));
        return VivoResponseBody.success(ImmutableMap.of("debtDetail", debtDetail));
    }

    private VivoRepayTrialResponse convertRepayTrialResponse(VivoRepayTrialResp.RepayTrialResponseInfo response) {
        VivoRepayTrialResponse vivoResponse = new VivoRepayTrialResponse();
        //中台试算明细
        LendOrder lendOrder = (LendOrder) HttpReqContextLocal.get().getArguments().get("serviceDataOrder" + response.getThirdOrderNo());
        OrderInfoResp orderInfoResp = (OrderInfoResp) HttpReqContextLocal.get().getArguments().get("serviceDataOrderPlan" + response.getThirdOrderNo());
        List<OrderPlanResp> plans = orderInfoResp.getPlans();
        List<OrderPlanResp> notRepayPlanList = plans
                .stream()
                .filter(plan -> ObjectUtils.notEqual("PAY_OFF", plan.getLendStatus()))
                .collect(Collectors.toList());
        vivoResponse.setTransRefNo(lendOrder.getSerial());
        vivoResponse.setPartnerTransRefNo(lendOrder.getOrderNo());
        vivoResponse.setTransAmt(lendOrder.getAmount().intValue());
        vivoResponse.setInstallTotalCnt(lendOrder.getStage());
        vivoResponse.setInstallCnt(CollectionUtils.isEmpty(notRepayPlanList) ? plans.get(plans.size() - 1).getStageNo() : notRepayPlanList.get(0).getStageNo());
        vivoResponse.setLoanTime(DateUtil.convert2Str(lendOrder.getLentTime(), DateUtil.SIMPLE_DATE_TIME_FORMAT));
        vivoResponse.setTransTime(DateUtil.convert2Str(lendOrder.getCreatedAt(), DateUtil.SIMPLE_DATE_TIME_FORMAT));
        vivoResponse.setYearInterest(String.format("%.6f", orderInfoResp.getAnnualFeeRate().doubleValue() / 100));
        vivoResponse.setDayInterest(String.format("%.6f", orderInfoResp.getFeeRate().doubleValue() / 30));
        vivoResponse.setYearTotalFeeRate(String.format("%.6f", orderInfoResp.getAnnualFeeRate().doubleValue() / 100));
        vivoResponse.setDayTotalFeeRate(String.format("%.6f", orderInfoResp.getFeeRate().doubleValue() / 30));
        vivoResponse.setMinimumRepay(response.getAmount());
        vivoResponse.setSurplusPayRepayAmt(response.getAmount());
        vivoResponse.setSurplusPayPrincipalAmt(response.getPrincipal());
        vivoResponse.setSurplusPayInteAmt(response.getFee());
        vivoResponse.setSurplusPayFineInteAmt(response.getInterest() + response.getLateFee());
        vivoResponse.setSurplusPayPrepayFee(response.getPrepaymentFee());
        vivoResponse.setSurplusPayOtherAmt(response.getWarrantyFee());
        //提前结清判定
        OrderPlanResp lastPlan = plans.get(plans.size() - 1);
        vivoResponse.setOrderStatus(lastPlan.getRepaidAt() != null && lastPlan.getRepaidAt().before(lastPlan.getRepaymentDate()) ? "06" : convertOrderStatus(orderInfoResp.getLendStatus()));
        vivoResponse.setRepaymentPlanList(this.convertPlanList(orderInfoResp, lendOrder, response));
        return vivoResponse;
    }

    private List<VivoRepayTrialResponse.RepaymentPlan> convertPlanList(OrderInfoResp orderInfoResp, LendOrder lendOrder, VivoRepayTrialResp.RepayTrialResponseInfo repayTrialTotalResp) {
        List<VivoRepayTrialResponse.RepaymentPlan> repaymentPlanList = new ArrayList<>();
        //提取非提前结清订单列表
        List<OrderPlanResp> notPreyPayList = orderInfoResp.getPlans()
                .stream()
                .filter(plan -> !(plan.getRepaidAt() != null && plan.getRepaidAt().before(plan.getRepaymentDate())))
                .collect(Collectors.toList());
        for (OrderPlanResp stageRepayTrial : notPreyPayList) {
            VivoRepayTrialResponse.RepaymentPlan repaymentPlan = new VivoRepayTrialResponse.RepaymentPlan();
            repaymentPlan.setTransRefNo(lendOrder.getSerial());
            repaymentPlan.setInstallTotalCnt(lendOrder.getStage());
            repaymentPlan.setInstallCnt(stageRepayTrial.getStageNo());

            repaymentPlan.setTotalAmt(stageRepayTrial.getAmount());
            repaymentPlan.setPayPrincipalAmt(stageRepayTrial.getPrincipal());
            repaymentPlan.setPayInteAmt(stageRepayTrial.getFee());
            repaymentPlan.setPayFineInteAmt(stageRepayTrial.getLateFee() + stageRepayTrial.getInterest());
            repaymentPlan.setPayOtherAmt(stageRepayTrial.getWarrantyFee());
            repaymentPlan.setPayFee(stageRepayTrial.getPrepaymentFee());

            repaymentPlan.setActualTotalAmt(stageRepayTrial.getAmount() - stageRepayTrial.getLeftAmount());
            repaymentPlan.setActualPayPrincipalAmt(stageRepayTrial.getPrincipal() - stageRepayTrial.getLeftPrincipal());
            repaymentPlan.setActualPayInteAmt(stageRepayTrial.getFee() - stageRepayTrial.getLeftFee());
            repaymentPlan.setActualPayFineInteAmt(stageRepayTrial.getLateFee() + stageRepayTrial.getInterest() - stageRepayTrial.getLeftLateFee() - stageRepayTrial.getLeftInterest());
            repaymentPlan.setActualPayOtherAmt(stageRepayTrial.getWarrantyFee() - stageRepayTrial.getLeftWarrantyFee());
            repaymentPlan.setActualPayFee(stageRepayTrial.getPrepaymentFee() - stageRepayTrial.getLeftPrepaymentFee());


            repaymentPlan.setPayOffFlag(stageRepayTrial.getLendStatus().equals("PAY_OFF") ? "Y" : "N");
            repaymentPlan.setPayDate(DateUtil.convert2Str(stageRepayTrial.getRepaymentDate(), DateUtil.SECOND_DATE_FORMAT));
            repaymentPlan.setBillDay(DateUtil.convert2Str(stageRepayTrial.getRepaymentDate(), DateUtil.SECOND_DATE_FORMAT));
            if (stageRepayTrial.getRepaidAt() != null) {
                repaymentPlan.setActualRepayTime(DateUtil.convert2Str(stageRepayTrial.getRepaidAt(), DateUtil.SIMPLE_DATE_TIME_FORMAT));
                if (stageRepayTrial.getLendStatus().equals("PAY_OFF")) {
                    repaymentPlan.setActualPayTime(DateUtil.convert2Str(stageRepayTrial.getRepaidAt(), DateUtil.SIMPLE_DATE_TIME_FORMAT));
                }
            }
            repaymentPlan.setPayStatus(stageRepayTrial.getRepaidAt() != null && stageRepayTrial.getRepaidAt().before(stageRepayTrial.getRepaymentDate()) ? "08" : convertPlanStatus(stageRepayTrial.getLendStatus(), stageRepayTrial.getExceedStatus()));
            repaymentPlan.setReductionTotalAmt(stageRepayTrial.getCouponFeeDownAmount() + stageRepayTrial.getCouponWarrantyFeeDownAmount());
            repaymentPlan.setReductionInteAmt(stageRepayTrial.getCouponFeeDownAmount());
            repaymentPlan.setReductionOtherAmt(stageRepayTrial.getCouponWarrantyFeeDownAmount());
            repaymentPlanList.add(repaymentPlan);
        }
        //提取提前结清订单列表
        List<OrderPlanResp> preyPayList = orderInfoResp.getPlans()
                .stream()
                .filter(plan -> plan.getRepaidAt() != null && plan.getRepaidAt().before(plan.getRepaymentDate()))
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(preyPayList)) {
            VivoRepayTrialResponse.RepaymentPlan repaymentPlan = new VivoRepayTrialResponse.RepaymentPlan();
            for (OrderPlanResp stageRepayTrial : preyPayList) {

                repaymentPlan.setTransRefNo(lendOrder.getSerial());
                repaymentPlan.setInstallTotalCnt(lendOrder.getStage());
                repaymentPlan.setInstallCnt(preyPayList.get(0).getStageNo());

                repaymentPlan.setTotalAmt(repaymentPlan.getTotalAmt() + stageRepayTrial.getAmount());
                repaymentPlan.setPayPrincipalAmt(repaymentPlan.getPayPrincipalAmt() + stageRepayTrial.getPrincipal());
                repaymentPlan.setPayInteAmt(repaymentPlan.getPayInteAmt() + stageRepayTrial.getFee());
                repaymentPlan.setPayFineInteAmt(repaymentPlan.getPayFineInteAmt() + stageRepayTrial.getLateFee() + stageRepayTrial.getInterest());
                repaymentPlan.setPayOtherAmt(repaymentPlan.getPayOtherAmt() + stageRepayTrial.getWarrantyFee());
                repaymentPlan.setPayFee(repaymentPlan.getPayFee() + stageRepayTrial.getPrepaymentFee());

                repaymentPlan.setActualTotalAmt(repaymentPlan.getActualTotalAmt() + stageRepayTrial.getAmount() - stageRepayTrial.getLeftAmount());
                repaymentPlan.setActualPayPrincipalAmt(repaymentPlan.getActualPayPrincipalAmt() + stageRepayTrial.getPrincipal() - stageRepayTrial.getLeftPrincipal());
                repaymentPlan.setActualPayInteAmt(repaymentPlan.getActualPayInteAmt() + stageRepayTrial.getFee() - stageRepayTrial.getLeftFee());
                repaymentPlan.setActualPayFineInteAmt(repaymentPlan.getActualPayFineInteAmt()+stageRepayTrial.getLateFee() + stageRepayTrial.getInterest() - stageRepayTrial.getLeftLateFee() - stageRepayTrial.getLeftInterest());
                repaymentPlan.setActualPayOtherAmt(repaymentPlan.getActualPayOtherAmt()+stageRepayTrial.getWarrantyFee() - stageRepayTrial.getLeftWarrantyFee());
                repaymentPlan.setActualPayFee(repaymentPlan.getActualPayFee() + stageRepayTrial.getPrepaymentFee() - stageRepayTrial.getLeftPrepaymentFee());


                repaymentPlan.setPayOffFlag(stageRepayTrial.getLendStatus().equals("PAY_OFF") ? "Y" : "N");
                repaymentPlan.setPayDate(DateUtil.convert2Str(stageRepayTrial.getRepaymentDate(), DateUtil.SECOND_DATE_FORMAT));
                repaymentPlan.setBillDay(DateUtil.convert2Str(stageRepayTrial.getRepaymentDate(), DateUtil.SECOND_DATE_FORMAT));
                if (stageRepayTrial.getRepaidAt() != null) {
                    repaymentPlan.setActualRepayTime(DateUtil.convert2Str(stageRepayTrial.getRepaidAt(), DateUtil.SIMPLE_DATE_TIME_FORMAT));
                    if (stageRepayTrial.getLendStatus().equals("PAY_OFF")) {
                        repaymentPlan.setActualPayTime(DateUtil.convert2Str(stageRepayTrial.getRepaidAt(), DateUtil.SIMPLE_DATE_TIME_FORMAT));
                    }
                }
                repaymentPlan.setPayStatus(stageRepayTrial.getRepaidAt() != null && stageRepayTrial.getRepaidAt().before(stageRepayTrial.getRepaymentDate()) ? "08" : convertPlanStatus(stageRepayTrial.getLendStatus(), stageRepayTrial.getExceedStatus()));
                repaymentPlan.setReductionTotalAmt(repaymentPlan.getReductionTotalAmt() + this.prePayReductionAmt(stageRepayTrial.getFee(), stageRepayTrial.getCouponFeeDownAmount()) + this.prePayReductionAmt(stageRepayTrial.getWarrantyFee(), stageRepayTrial.getCouponWarrantyFeeDownAmount()));
                repaymentPlan.setReductionInteAmt(repaymentPlan.getReductionInteAmt() + this.prePayReductionAmt(stageRepayTrial.getFee(), stageRepayTrial.getCouponFeeDownAmount()));
                repaymentPlan.setReductionOtherAmt(repaymentPlan.getReductionOtherAmt() + this.prePayReductionAmt(stageRepayTrial.getWarrantyFee(), stageRepayTrial.getCouponWarrantyFeeDownAmount()));
            }
                repaymentPlanList.add(repaymentPlan);


        }

        return repaymentPlanList;
    }

    /**
     * 提前结清场景下优惠金额计算规则
     * 只有在应还金额大于0时才累加相应的优惠金额
     * @param payAmt
     * @param reductionAmt
     * @return
     */
    private Integer prePayReductionAmt(Integer payAmt, Integer reductionAmt) {
        payAmt = Optional.ofNullable(payAmt).orElse(0);
        reductionAmt = Optional.ofNullable(reductionAmt).orElse(0);
        return payAmt > 0 ? reductionAmt : 0;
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
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("VIVO还款试算异常", throwable);
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode().equals(se.getErrorCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.NO_ORDER_NO);
            } else if (ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode().equals(se.getErrorCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.LEND_ORDER_NOT_EXIST);
            } else if (ChannelBusinessErrorEnum.ORDER_NO_PLAN.getCode().equals(se.getErrorCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.CAN_REPAY_NOT_EXIST);
            } else if (ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getCode().equals(se.getErrorCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.CAN_REPAY_NOT_EXIST);
            } else if (ChannelBusinessErrorEnum.OVERDURE_REPAY_OFF_ERROR.getCode().equals(se.getErrorCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.CAN_REPAY_NOT_EXIST);
            } else {
                return VivoResponseBody.failure(RespVivoSysCode.OTHER_REPAY_ERROR.getCode(), se.getErrorMessage());
            }
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), se.getErrorMessage());
        } else {
            return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), throwable.toString());
        }
    }

}
