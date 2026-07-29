package cn.caijiajia.channelcore.difference.skzx.service.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.LoanStatusEnum;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.PlanStatusEnum;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.RepayTypeEnum;
import cn.caijiajia.channelcore.difference.skzx.constants.repay.CompensateType;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.PlanInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.SkzxLendSubmitRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay.LoanInfoSync;
import cn.caijiajia.channelcore.enums.RepayModeEnum;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 360数科智信还款计划相关服务
 *
 * @author wuxiaoxing
 * @date 2022/12/16 15:19
 */
@Service
public class SkzxRepayPlanService {

    @Resource
    private ILendBasicService lendBasicService;

    /**
     * 构建还款计划信息
     *
     * @param orderInfoResp 订单信息响应
     * @return 还款计划列表
     */
    public List<PlanInfo> buildPlanInfoList(OrderInfoResp orderInfoResp) {
        return orderInfoResp.getPlans().stream().map(e -> {
            String startDate = DateUtil.convert2Str(orderInfoResp.getFirstInterestDate(), DateUtil.SECOND_DATE_FORMAT);
            if (1 != e.getStageNo()) {
                OrderPlanResp planInfo = orderInfoResp.getPlans().stream().filter(e1->e.getStageNo()-1 == e1.getStageNo()).findFirst().orElse(null);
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
                    .actPrinAmt(NumberUtil.fen2Yuan(e.getPrincipal() - e.getLeftPrincipal()))
                    .actIntAmt(NumberUtil.fen2Yuan(e.getFee() - e.getLeftFee()))
                    .actOintAmt(NumberUtil.fen2Yuan(e.getInterest() - e.getLeftInterest()))
                    .actFeeAmt(NumberUtil.fen2Yuan(e.getPrepaymentFee() - e.getLeftPrepaymentFee()))
                    .actLateFeeAmt(NumberUtil.fen2Yuan(e.getLateFee() - e.getLeftLateFee()))
                    .actOtherAmt(NumberUtil.fen2Yuan(e.getPaidAmcFee()))
                    .actGuaranteeAmt(NumberUtil.fen2Yuan(e.getWarrantyFee() - e.getLeftWarrantyFee()))
//                    .actAdviceAmt()
//                    .actInsureAmt()
//                    .actDeductAmt()
                    .graceDate(DateUtil.convert2Str(DateUtil.plusDay(e.getRepaymentDate(), 3), DateUtil.SECOND_DATE_FORMAT))
                    .build();
            converPlanStatus(planInfo, e);
            return planInfo;
        }).collect(Collectors.toList());
    }

    private void converPlanStatus(PlanInfo planInfo, OrderPlanResp orderPlanResp) {
        StagePlanStatus stagePlanStatus = StagePlanStatus.valueOf(orderPlanResp.getLendStatus());
        if (StagePlanStatus.PAY_OFF.equals(stagePlanStatus)) {
            planInfo.setPlanStatus(PlanStatusEnum.SETTLE.getCode());
            planInfo.setSettleTime(DateUtil.convert2Str(orderPlanResp.getRepaidAt(), DateUtil.SECOND_DATE_FORMAT));
        } else {
            if (new DateTime(new Date()).withTimeAtStartOfDay().toDate().after(orderPlanResp.getRepaymentDate())) {
                planInfo.setPlanStatus(PlanStatusEnum.OVERDUE.getCode());
            } else {
                planInfo.setPlanStatus(PlanStatusEnum.NORMAL.getCode());
            }
        }
    }

    /**
     * 构建LoanInfoSync
     * @param lendOrder 借款订单
     * @param orderInfoResp 订单信息响应
     * @return LoanInfoSync
     */
    public LoanInfoSync buildLoanInfoSync(LendOrder lendOrder, OrderInfoResp orderInfoResp) {
        LendOrderExt lendOrderExt = lendBasicService.queryExtBySerialAndChannel(lendOrder.getSerial(), lendOrder.getChannel());
        SkzxLendSubmitRequest skzxLendSubmitRequest = JSON.parseObject(lendOrderExt.getExtInfo(), SkzxLendSubmitRequest.class);
        LoanInfoSync loanInfoSync = LoanInfoSync.builder()
                .userId(lendOrder.getCuid())
                .loanApplyNo(lendOrder.getSerial())
                .partnerLoanNo(lendOrder.getSerial())
                .productCode(skzxLendSubmitRequest.getProductCode())
                .loanBal(NumberUtil.fen2Yuan(orderInfoResp.getPlans().stream().mapToInt(OrderPlanResp::getLeftPrincipal).sum()))
                .overDueDays(String.valueOf(orderInfoResp.getExceedDay()))
//                .status()
                .statusTime(DateUtil.convert2Str(lendOrder.getUpdatedAt(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE))
//                .settleTime()
                .build();
        converLoanStatus(loanInfoSync, orderInfoResp);
        // 处理代偿相关信息
        determineCompensateInfo(loanInfoSync, orderInfoResp);
        return loanInfoSync;
    }

    private void converLoanStatus(LoanInfoSync loanInfoSync, OrderInfoResp orderInfoResp) {
        StageOrderStatus stageOrderStatus = StageOrderStatus.valueOf(orderInfoResp.getLendStatus());
        switch (stageOrderStatus) {
            case PAY_OFF:
                loanInfoSync.setStatus(LoanStatusEnum.PAY_OFF.getCode());
                loanInfoSync.setSettleTime(DateUtil.convert2Str(orderInfoResp.getSettleDate(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE));
                break;
            case EXCEED:
                loanInfoSync.setStatus(LoanStatusEnum.EXCEED.getCode());
                break;
            default:
                loanInfoSync.setStatus(LoanStatusEnum.LENDING.getCode());
                break;
        }
    }

    /**
     * 判断并设置代偿相关信息
     *  - 所有出让订单统一标记为逾期代偿(OCP)
     *  - 不区分提前代偿(ECP)、按期代偿(TCP)、逾期代偿(OCP)
     *  - 未出让代偿状态不设置
     * @param loanInfoSync 贷款信息同步对象
     * @param orderInfoResp 订单信息响应
     */
    private void determineCompensateInfo(LoanInfoSync loanInfoSync, OrderInfoResp orderInfoResp) {
        StageOrderStatus stageOrderStatus = StageOrderStatus.valueOf(orderInfoResp.getLendStatus());
        // 未出让,无代偿
        if (!StageOrderStatus.SOLD.equals(stageOrderStatus)) {
            return;
        }

        // 特殊场景: 出让后当做逾期代偿
        loanInfoSync.setCompensateType(CompensateType.OCP.getCode());
        // 已出让,设置出让时间
        if (orderInfoResp.getSoldTime() != null) {
            loanInfoSync.setCompensateDate(DateUtil.convert2Str(
                    orderInfoResp.getSoldTime(),
                    DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE));
        }
    }

    /**
     * 转换还款方式
     * @param repayType 还款方式
     * @return 还款方式
     */
    public String converRepayType(String repayType) {
        if(StringUtils.isBlank(repayType)){
            return  RepayTypeEnum.BY_STAGE.getCode();
        }
        RepayModeEnum repayMode = RepayModeEnum.valueOf(repayType);
        switch (repayMode) {
            case PAYOFF:
                return RepayTypeEnum.EARLY_PAY_OFF.getCode();
            case SINGLE:
                return RepayTypeEnum.BY_STAGE.getCode();
            default:
                return RepayTypeEnum.BY_AMOUNT.getCode();
        }
    }
}
