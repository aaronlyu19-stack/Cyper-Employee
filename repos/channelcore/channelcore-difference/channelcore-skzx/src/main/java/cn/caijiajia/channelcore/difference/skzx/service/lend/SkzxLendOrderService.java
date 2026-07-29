package cn.caijiajia.channelcore.difference.skzx.service.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.*;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.LoanInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.PlanInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.SkzxLendResultNotify;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.SkzxLendSubmitRequest;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 360数科智信借款订单相关服务
 *
 * @author wuxiaoxing
 * @date 2022/12/16 18:14
 */
@Service
public class SkzxLendOrderService {

    @Resource
    private ILendBasicService lendBasicService;

    /**
     * 构建还款计划信息列表
     * @param orderInfoResp 订单信息响应
     * @param loanStatus 订单状态
     * @return 还款计划列表
     */
    public List<PlanInfo> buildPlanInfoList(OrdersInfo orderInfoResp, String loanStatus) {
        if (!ResultStatusEnum.SUCCESS.getCode().equals(loanStatus)) {
            return Lists.newArrayList();
        }
        return orderInfoResp.getPlanInfoList().stream().map(e -> {
            String startDate = DateUtil.convert2Str(orderInfoResp.getFirstInterestDate(), DateUtil.SECOND_DATE_FORMAT);
            if (1 != e.getStageNo()) {
                OrdersInfo.PlanInfo planInfo = orderInfoResp.getPlanInfoList().stream().filter(e1->e.getStageNo()-1 == e1.getStageNo()).findFirst().orElse(null);
                if(Objects.nonNull(planInfo)){
                    startDate = DateUtil.convert2Str(planInfo.getRepaymentDate(), DateUtil.SECOND_DATE_FORMAT);
                }
            }
            PlanInfo planInfo = PlanInfo.builder()
                    .planNo(e.getStagePlanNo())
                    .term(e.getStageNo().toString())
                    .startDate(startDate)
                    .dueDate(DateUtil.convert2Str(e.getRepaymentDate(), DateUtil.SECOND_DATE_FORMAT))
                    .prinAmt(NumberUtil.fen2Yuan(e.getPrincipal()))
                    .intAmt(NumberUtil.fen2Yuan(e.getFee()))
                    .ointAmt(NumberUtil.fen2Yuan(e.getInterest()))
                    .feeAmt(NumberUtil.fen2Yuan(e.getPrepaymentFee()))
                    .lateFeeAmt(NumberUtil.fen2Yuan(e.getLateFee()))
                    .otherAmt(NumberUtil.fen2Yuan(e.getAmcFee()))
                    .guaranteeAmt(NumberUtil.fen2Yuan(e.getWarrantyFee()))
//                    .adviceAmt()
//                    .insureAmt()
//                    .deductAmt()
                    .actPrinAmt(NumberUtil.fen2Yuan(e.getPaidPrincipal()))
                    .actIntAmt(NumberUtil.fen2Yuan(e.getPaidFee()))
                    .actOintAmt(NumberUtil.fen2Yuan(e.getPaidInterest()))
                    .actFeeAmt(NumberUtil.fen2Yuan(e.getPaidPrepaymentFee()))
                    .actLateFeeAmt(NumberUtil.fen2Yuan(e.getPaidLateFee()))
                    .actOtherAmt(NumberUtil.fen2Yuan(e.getPaidAmcFee()))
                    .actGuaranteeAmt(NumberUtil.fen2Yuan(e.getPaidWarrantyFee()))
//                    .actAdviceAmt()
//                    .actInsureAmt()
//                    .actDeductAmt()
                    .graceDate(DateUtil.convert2Str(DateUtil.plusDay(e.getRepaymentDate(), 3), DateUtil.SECOND_DATE_FORMAT))
                    .build();
            converPlanStatus(planInfo, e);
            return planInfo;
        }).collect(Collectors.toList());
    }

    private void converPlanStatus(PlanInfo planInfo, OrdersInfo.PlanInfo orderPlanInfo) {
        StagePlanStatus stagePlanStatus = StagePlanStatus.valueOf(orderPlanInfo.getLendStatus());
        if (StagePlanStatus.PAY_OFF.equals(stagePlanStatus)) {
            planInfo.setPlanStatus(PlanStatusEnum.SETTLE.getCode());
            planInfo.setSettleTime(DateUtil.convert2Str(orderPlanInfo.getRepaidAt(), DateUtil.SECOND_DATE_FORMAT));
        } else {
            if (new DateTime(new Date()).withTimeAtStartOfDay().toDate().after(orderPlanInfo.getRepaymentDate())) {
                planInfo.setPlanStatus(PlanStatusEnum.OVERDUE.getCode());
            } else {
                planInfo.setPlanStatus(PlanStatusEnum.NORMAL.getCode());
            }
        }
    }

    /**
     * 构建LoanInfo
     * @param orderInfoResp 订单信息响应
     * @param lendOrder 借款订单
     * @param loanStatus 订单状态
     * @return LoanInfo
     */
    public LoanInfo buildLoanInfo(OrdersInfo orderInfoResp, LendOrder lendOrder, String loanStatus) {
        if (!ResultStatusEnum.SUCCESS.getCode().equals(loanStatus)) {
            return null;
        }
        LendOrderExt lendOrderExt = lendBasicService.queryExtBySerialAndChannel(lendOrder.getSerial(), lendOrder.getChannel());
        SkzxLendSubmitRequest skzxLendSubmitRequest = JSON.parseObject(lendOrderExt.getExtInfo(), SkzxLendSubmitRequest.class);
        List<OrdersInfo.PlanInfo> planInfos = orderInfoResp.getPlanInfoList()
                .stream().sorted(Comparator.comparing(OrdersInfo.PlanInfo::getRepaymentDate, Comparator.reverseOrder()))
                .collect(Collectors.toList());
        LoanInfo loanInfo = LoanInfo.builder()
                .userId(lendOrder.getCuid())
                .loanApplyNo(lendOrder.getSerial())
                .partnerLoanNo(lendOrder.getSerial())
                .productCode(skzxLendSubmitRequest.getProductCode())
                .loanAmt(NumberUtil.fen2Yuan(orderInfoResp.getPrincipal()))
                .loanBal(NumberUtil.fen2Yuan(orderInfoResp.getOrderLeftPrincipal()))
                .term(orderInfoResp.getStage().toString())
                .repayMethod(RepayMethodEnum.EQUAL_PRINCIPAL_INTEREST.getCode())
                .loanTime(DateUtil.convert2Str(lendOrder.getCreatedAt(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE))
                .cashDate(DateUtil.convert2Str(orderInfoResp.getFirstInterestDate(), DateUtil.SECOND_DATE_FORMAT))
                .instDate(DateUtil.convert2Str(orderInfoResp.getFirstInterestDate(), DateUtil.SECOND_DATE_FORMAT))
                .endDate(DateUtil.convert2Str(planInfos.get(0).getRepaymentDate(), DateUtil.SECOND_DATE_FORMAT))
                .bankCode(skzxLendSubmitRequest.getBankCardInfo().getBankCode())
                .userName(skzxLendSubmitRequest.getBankCardInfo().getUserName())
                .bankCardNo(skzxLendSubmitRequest.getBankCardInfo().getBankCardNo())
                .repayDay(DateUtil.convert2Str(planInfos.get(0).getRepaymentDate(), DateUtil.SECOND_DATE_FORMAT).substring(6))
                .overDueDays(orderInfoResp.getExceedDay().toString())
                .statusTime(DateUtil.convert2Str(lendOrder.getUpdatedAt(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE))
                .lender("还呗合作持牌机构")
                .yearRate(orderInfoResp.getAnnualFeeRate().divide(BigDecimal.valueOf(100),4, RoundingMode.HALF_UP).toPlainString())
                .rateType("0")
                .build();
        converLoanStatus(loanInfo, orderInfoResp);
        return loanInfo;
    }

    private void converLoanStatus(LoanInfo loanInfo, OrdersInfo ordersInfo) {
        StageOrderStatus stageOrderStatus = StageOrderStatus.valueOf(ordersInfo.getLendStatus());
        switch (stageOrderStatus) {
            case PAY_OFF:
                loanInfo.setStatus(LoanStatusEnum.PAY_OFF.getCode());
                loanInfo.setSettleTime(DateUtil.convert2Str(ordersInfo.getSettleDate(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE));
                break;
            case EXCEED:
                loanInfo.setStatus(LoanStatusEnum.EXCEED.getCode());
                break;
            default:
                loanInfo.setStatus(LoanStatusEnum.LENDING.getCode());
                break;
        }
    }

    public void converLoanStatus(LendOrder lendOrder, SkzxLendResultNotify skzxLendResultNotify) {
        LendOrderStatusEnum lendOrderStatusEnum = LendOrderStatusEnum.valueOf(lendOrder.getLoanStatus());
        switch (lendOrderStatusEnum) {
            case LEND_SUCCESS:
            case PAY_OFF:
            case EXCEED:
                skzxLendResultNotify.setLoanStatus(ResultStatusEnum.SUCCESS.getCode());
                break;
            case LEND_FAIL:
            case SUBMIT_FAIL:
                skzxLendResultNotify.setLoanStatus(ResultStatusEnum.FAIL.getCode());
                skzxLendResultNotify.setReasonCode(ReasonCodeEnum.REJECT.getCode());
                skzxLendResultNotify.setReasonMsg(lendOrder.getMessage());
                break;
            default:
                skzxLendResultNotify.setLoanStatus(ResultStatusEnum.PROCESSING.getCode());
                break;
        }
    }
}
