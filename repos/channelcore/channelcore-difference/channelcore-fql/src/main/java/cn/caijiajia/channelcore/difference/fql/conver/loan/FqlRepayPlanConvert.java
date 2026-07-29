package cn.caijiajia.channelcore.difference.fql.conver.loan;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.fql.constants.repay.RepayStateEnum;
import cn.caijiajia.channelcore.difference.fql.constants.repay.RepaySubStateEnum;
import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.loan.FqlRepayPlanRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.loan.FqlRepayPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import com.alibaba.fastjson.JSON;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static cn.caijiajia.channelcore.utils.DateUtil.STANDARD_DATE_FORMAT;
import static cn.caijiajia.channelcore.utils.DateUtil.STANDARD_DATE_TIME_FORMAT;

/**
 * 还款计划查询
 *
 * @author wangtaotao
 */
@HttpHandlerConvertor(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "repayPlan")
public class FqlRepayPlanConvert extends FqlGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        FqlRepayPlanRequest fqlRepayPlanRequest = JSON.parseObject(obj.toString(), FqlRepayPlanRequest.class);
        ValidateUtil.validate(fqlRepayPlanRequest);
        return RepayPlanRequest.builder()
                .userId(fqlRepayPlanRequest.getOpenId())
                .thirdOrderNo(fqlRepayPlanRequest.getFqlOrderId())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        return convertRepayPlanResponse((RepayPlanResponse) obj);
    }


    private FqlRepayPlanResponse convertRepayPlanResponse(RepayPlanResponse response) {
        LendOrder lendOrder = (LendOrder) HttpReqContextLocal.getArgs().get("serviceDataOrder");
        OrderInfoResp orderInfoResp = (OrderInfoResp) HttpReqContextLocal.getArgs().get("serviceData");
        List<FqlRepayPlanResponse.RepayDetail> repayDetailList = Lists.newArrayList();
        int paidAmount = 0;
        int repayAmount = 0;
        int dueAmount = 0;
        int feeAmount = 0;
        int serviceFee = 0;
        int guaranteeFee = 0;
        int paidFqNum = 0;

        for (RepayPlanResponse.PlanResponse planResponse : response.getRepayPlans()) {
            for (OrderPlanResp orderPlanResp : orderInfoResp.getPlans()) {
                if (planResponse.getPeriodNo().equals(orderPlanResp.getStageNo())) {
                    FqlRepayPlanResponse.RepayDetail repayDetail = FqlRepayPlanResponse.RepayDetail.builder()
                            .partnerRepayId(orderPlanResp.getStagePlanNo())
                            .repayId(orderPlanResp.getStagePlanNo())
                            .fqlOrderId(lendOrder.getSerial())
                            .partnerOrderId(lendOrder.getSerial())
                            .fqIndex(orderPlanResp.getStageNo())
                            .fqNum(lendOrder.getStage())
                            .paidAmount(NumberUtil.fen2YuanDouble(orderPlanResp.getAmount() - orderPlanResp.getLeftAmount()))
                            .realRepayDate(Objects.nonNull(orderPlanResp.getRepaidAt()) ? DateUtil.convert2Str(orderPlanResp.getRepaidAt(), STANDARD_DATE_FORMAT) : null)
                            .repayAmount(NumberUtil.fen2YuanDouble(orderPlanResp.getLeftAmount()))
                            .dueAmount(NumberUtil.fen2YuanDouble(orderPlanResp.getAmount()))
                            .monPay(NumberUtil.fen2YuanDouble(orderPlanResp.getAmount()))
                            .capitalAmount(NumberUtil.fen2YuanDouble(orderPlanResp.getPrincipal()))
                            .feeAmount(NumberUtil.fen2YuanDouble(orderPlanResp.getFee() + orderPlanResp.getWarrantyFee() + orderPlanResp.getPrepaymentFee()))
                            .serviceFee(NumberUtil.fen2YuanDouble(orderPlanResp.getFee()))
                            .guaranteeFee(NumberUtil.fen2YuanDouble(orderPlanResp.getWarrantyFee()))
                            .penaltyAmount(NumberUtil.fen2YuanDouble(orderPlanResp.getLateFee() + orderPlanResp.getInterest()))
                            .yearRate(orderInfoResp.getAnnualFeeRate().multiply(new BigDecimal(100)).intValue())
                            .repayDate(DateUtil.convert2Str(orderPlanResp.getRepaymentDate(), STANDARD_DATE_FORMAT))
                            .ldAmount(NumberUtil.fen2YuanDouble(orderPlanResp.getPrepaymentFee()))
                            .build();
                    convertRepayState(repayDetail, orderPlanResp);
                    paidAmount += orderPlanResp.getAmount() - orderPlanResp.getLeftAmount();
                    repayAmount += orderPlanResp.getLeftAmount();
                    dueAmount += orderPlanResp.getAmount();
                    feeAmount += orderPlanResp.getFee() + orderPlanResp.getWarrantyFee() + orderPlanResp.getPrepaymentFee();
                    serviceFee += orderPlanResp.getFee();
                    guaranteeFee += orderPlanResp.getWarrantyFee();
                    if ("PAY_OFF".equals(orderPlanResp.getLendStatus())) {
                        paidFqNum += 1;
                    }
                    repayDetailList.add(repayDetail);

                }
            }
        }

        return FqlRepayPlanResponse.builder()
                .capitalAmount(NumberUtil.fen2YuanDouble(lendOrder.getAmount().intValue()))
                .paidAmount(NumberUtil.fen2YuanDouble(paidAmount))
                .paidFqNum(paidFqNum)
                .repayAmount(NumberUtil.fen2YuanDouble(repayAmount))
                .dueAmount(NumberUtil.fen2YuanDouble(dueAmount))
                .feeAmount(NumberUtil.fen2YuanDouble(feeAmount))
                .serviceFee(NumberUtil.fen2YuanDouble(serviceFee))
                .guaranteeFee(NumberUtil.fen2YuanDouble(guaranteeFee))
                .fqlOrderId(lendOrder.getSerial())
                .partnerOrderId("H" + lendOrder.getSerial())
                .repayState(convertOrderStatus(orderInfoResp.getLendStatus()))
                .fqNum(lendOrder.getStage())
                .ratioYear(orderInfoResp.getAnnualFeeRate().multiply(new BigDecimal(100)).intValue())
                .orderCreateTime(DateUtil.convert2Str(lendOrder.getCreatedAt(), STANDARD_DATE_TIME_FORMAT))
                .repayDay(DateUtil.getDayOfMonth(orderInfoResp.getPlans().get(0).getRepaymentDate().getTime()))
                .notAllowRepay(0 == response.getCanPrepay() ? 0 : 1)
                .repayDetailList(repayDetailList)
                .build();
    }

    private Integer convertOrderStatus(String lendStatus) {
        StageOrderStatus orderStatus = StageOrderStatus.valueOf(lendStatus);
        switch (orderStatus) {
            case PAY_OFF:
                return RepayStateEnum.PAY_OFF.getCode();
            case EXCEED:
                return RepayStateEnum.EXCEED.getCode();
            default:
                return RepayStateEnum.LENDING.getCode();
        }
    }

    private void convertRepayState(FqlRepayPlanResponse.RepayDetail repayDetail, OrderPlanResp orderPlanResp) {
        if ("PAY_OFF".equals(orderPlanResp.getLendStatus())) {
            repayDetail.setRepayState(RepayStateEnum.PAY_OFF.getCode());
            if (orderPlanResp.getRepaidAt().before(orderPlanResp.getRepaymentDate())) {
                repayDetail.setRepaySubstate(RepaySubStateEnum.EARLY_PAY_OFF.getCode());
            } else if (orderPlanResp.getRepaidAt().after(new DateTime(orderPlanResp.getRepaymentDate()).plusDays(1).withTimeAtStartOfDay().toDate())) {
                repayDetail.setRepaySubstate(RepaySubStateEnum.EXCEED_PAY_OFF.getCode());
                repayDetail.setOverdueDate(DateUtil.convert2Str(orderPlanResp.getRepaymentDate(), STANDARD_DATE_FORMAT));
            } else {
                repayDetail.setRepaySubstate(RepaySubStateEnum.PAY_OFF.getCode());
            }
        } else {
            if (new Date().before(new DateTime(orderPlanResp.getRepaymentDate()).plusDays(1).withTimeAtStartOfDay().toDate())) {
                repayDetail.setRepayState(RepayStateEnum.LENDING.getCode());
            } else {
                repayDetail.setRepayState(RepayStateEnum.EXCEED.getCode());
                repayDetail.setOverdueDate(DateUtil.convert2Str(orderPlanResp.getRepaymentDate(), STANDARD_DATE_FORMAT));
            }
        }
    }

}
