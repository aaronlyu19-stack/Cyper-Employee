package cn.caijiajia.channelcore.difference.vivo.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.conver.VivoGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoPlanRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoPlanResponse;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepayPlanRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepayPlanResponse;
import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableMap;
import org.apache.commons.collections4.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

@HttpHandlerConvertor(routeName = VivoSystemConstant.RouteName_Code, routeKey = "vivoOrdersRepayPlan")
public class VivoRepayPlanConvert extends VivoGroovyHttpConvertor {


    @Override
    public Request convertorToRequest(Object obj) {
        VivoRepayPlanRequest vivoRepayPlanRequest = JSON.parseObject(obj.toString(), VivoRepayPlanRequest.class);
        ValidateUtil.validate(vivoRepayPlanRequest);
        List<RepayPlanRequest> repayPlanRequests = new ArrayList<>();
        for (String thirdOrderNo : vivoRepayPlanRequest.getTransRefNoList()) {
            repayPlanRequests.add(RepayPlanRequest.builder()
                    .userId(vivoRepayPlanRequest.getOpenId())
                    .thirdOrderNo(thirdOrderNo)
                    .build());
        }
        return VivoPlanRequest.builder().repayPlanRequests(repayPlanRequests).build();
    }

    @Override
    public Response convertToDto(Object obj) {
        VivoPlanResponse response = (VivoPlanResponse) obj;
        VivoResponseBody vivoResponse = VivoResponseBody.builder().build();
        Map<String,List> data=new HashMap<>();
        for (RepayPlanResponse repayPlanResponse : response.getRepayPlanResponses()) {
            LendOrder lendOrder = (LendOrder) HttpReqContextLocal.get().getArguments().get("serviceDataOrder" + repayPlanResponse.getThirdOrderNo());
            Map<String, List<VivoRepayPlanResponse.RepaymentPlan>> repayPlanMap = ImmutableMap.of(repayPlanResponse.getThirdOrderNo(), convertPlanList(repayPlanResponse, lendOrder));
            data.putAll(repayPlanMap);
        }
        vivoResponse.setData(ImmutableMap.of("repayPlanMap", data));
        return vivoResponse;
    }


    private List<VivoRepayPlanResponse.RepaymentPlan> convertPlanList(RepayPlanResponse orderInfoResp, LendOrder lendOrder) {
        List<VivoRepayPlanResponse.RepaymentPlan> repaymentPlanList = new ArrayList<>();
        //提取非提前结清订单列表
        List<RepayPlanResponse.PlanResponse> notPreyPayList = orderInfoResp.getRepayPlans()
                .stream()
                .filter(plan -> !(plan.getPayOffTime() != null && plan.getPayOffTime() < plan.getDueTime()))
                .collect(Collectors.toList());
        for (RepayPlanResponse.PlanResponse stageRepayPlan : notPreyPayList) {
            VivoRepayPlanResponse.RepaymentPlan repaymentPlan = new VivoRepayPlanResponse.RepaymentPlan();
            repaymentPlan.setTransRefNo(lendOrder.getSerial());
            repaymentPlan.setInstallTotalCnt(lendOrder.getStage());
            repaymentPlan.setInstallCnt(stageRepayPlan.getPeriodNo());
            repaymentPlan.setTotalAmt(stageRepayPlan.getAmount());
            repaymentPlan.setPayPrincipalAmt(stageRepayPlan.getPrincipal());
            repaymentPlan.setPayInteAmt(stageRepayPlan.getFee());
            repaymentPlan.setPayFineInteAmt(stageRepayPlan.getLateFee() + stageRepayPlan.getInterest());
            repaymentPlan.setPayOtherAmt(stageRepayPlan.getWarrantyFee());
            repaymentPlan.setPayFee(stageRepayPlan.getPrepaymentFee());

            repaymentPlan.setActualTotalAmt(stageRepayPlan.getActAmount());
            repaymentPlan.setActualPayPrincipalAmt(stageRepayPlan.getActPrincipal());
            repaymentPlan.setActualPayInteAmt(stageRepayPlan.getActFee());
            repaymentPlan.setActualPayFineInteAmt(stageRepayPlan.getActLateFee() + stageRepayPlan.getActInterest());
            repaymentPlan.setActualPayOtherAmt(stageRepayPlan.getActWarrantyFee());
            repaymentPlan.setActualPayFee(stageRepayPlan.getActPrepaymentFee());
            repaymentPlan.setPayOffFlag(stageRepayPlan.getBillStatus() == 2 ? "Y" : "N");
            repaymentPlan.setBillDay(DateUtil.convert2Str(new Date(stageRepayPlan.getDueTime()), DateUtil.SECOND_DATE_FORMAT));
            if (stageRepayPlan.getPayOffTime() != null) {
                repaymentPlan.setActualRepayTime(DateUtil.convert2Str(new Date(stageRepayPlan.getPayOffTime()), DateUtil.SIMPLE_DATE_TIME_FORMAT));
            }
            repaymentPlan.setPayStatus(stageRepayPlan.getPayOffTime() != null && stageRepayPlan.getPayOffTime() < stageRepayPlan.getDueTime() ? "08" : convertPlanStatus(stageRepayPlan.getBillStatus()));
            // 优惠金额
            repaymentPlan.setReductionTotalAmt(stageRepayPlan.getCouponFeeDownAmount() + stageRepayPlan.getCouponWarrantyFeeDownAmount());
            repaymentPlan.setReductionInteAmt(stageRepayPlan.getCouponFeeDownAmount());
            repaymentPlan.setReductionOtherAmt(stageRepayPlan.getCouponWarrantyFeeDownAmount());
            repaymentPlanList.add(repaymentPlan);
        }

        //提取提前结清订单列表
        List<RepayPlanResponse.PlanResponse> preyPayList = orderInfoResp.getRepayPlans()
                .stream()
                .filter(plan -> plan.getPayOffTime() != null && plan.getPayOffTime() < plan.getDueTime())
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(preyPayList)) {
            VivoRepayPlanResponse.RepaymentPlan repaymentPlan = new VivoRepayPlanResponse.RepaymentPlan();
            for (RepayPlanResponse.PlanResponse stageRepayPlan : preyPayList) {

                repaymentPlan.setTransRefNo(lendOrder.getSerial());
                repaymentPlan.setInstallTotalCnt(lendOrder.getStage());
                repaymentPlan.setInstallCnt(preyPayList.get(0).getPeriodNo());
                repaymentPlan.setTotalAmt(repaymentPlan.getTotalAmt() + stageRepayPlan.getAmount());
                repaymentPlan.setPayPrincipalAmt(repaymentPlan.getPayPrincipalAmt() + stageRepayPlan.getPrincipal());
                repaymentPlan.setPayInteAmt(repaymentPlan.getPayInteAmt() + stageRepayPlan.getFee());
                repaymentPlan.setPayFineInteAmt(repaymentPlan.getPayFineInteAmt() + stageRepayPlan.getLateFee() + stageRepayPlan.getInterest());
                repaymentPlan.setPayOtherAmt(repaymentPlan.getPayOtherAmt() + stageRepayPlan.getWarrantyFee());
                repaymentPlan.setPayFee(repaymentPlan.getPayFee() + stageRepayPlan.getPrepaymentFee());

                repaymentPlan.setActualTotalAmt(repaymentPlan.getActualTotalAmt() + stageRepayPlan.getActAmount());
                repaymentPlan.setActualPayPrincipalAmt(repaymentPlan.getActualPayPrincipalAmt() + stageRepayPlan.getActPrincipal());
                repaymentPlan.setActualPayInteAmt(repaymentPlan.getActualPayInteAmt() + stageRepayPlan.getActFee());
                repaymentPlan.setActualPayFineInteAmt(repaymentPlan.getActualPayFineInteAmt() + stageRepayPlan.getActLateFee() + stageRepayPlan.getActInterest());
                repaymentPlan.setActualPayOtherAmt(repaymentPlan.getActualPayOtherAmt() + stageRepayPlan.getActWarrantyFee());
                repaymentPlan.setActualPayFee(repaymentPlan.getActualPayFee() + stageRepayPlan.getActPrepaymentFee());
                repaymentPlan.setPayOffFlag(stageRepayPlan.getBillStatus() == 2 ? "Y" : "N");
                repaymentPlan.setBillDay(DateUtil.convert2Str(new Date(stageRepayPlan.getDueTime()), DateUtil.SECOND_DATE_FORMAT));
                if (stageRepayPlan.getPayOffTime() != null) {
                    repaymentPlan.setActualRepayTime(DateUtil.convert2Str(new Date(stageRepayPlan.getPayOffTime()), DateUtil.SIMPLE_DATE_TIME_FORMAT));
                }
                repaymentPlan.setPayStatus(stageRepayPlan.getPayOffTime() != null && stageRepayPlan.getPayOffTime() < stageRepayPlan.getDueTime() ? "08" : convertPlanStatus(stageRepayPlan.getBillStatus()));
            }
                repaymentPlanList.add(repaymentPlan);


        }

        return repaymentPlanList;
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

    private String convertPlanStatus(Integer billStatus) {
        switch (billStatus) {
            case 1:
                return "00";
            case 2:
                return "03";
            case 3:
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
