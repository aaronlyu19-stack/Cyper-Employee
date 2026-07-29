package cn.caijiajia.channelcore.service.common.repay.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.integration.http.feign.loancore.LoanCoreDelegator;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.feignclient.constant.AssetTagEnum;
import cn.caijiajia.loan.feignclient.constant.TermStatusEnum;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.utils.LoanInfoMapping;

import com.aliyun.openservices.shade.com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * <pre>
 * 还款计划相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/24
 */
@Slf4j
@Service
public class RepayPlanServiceImpl implements IRepayPlanService {

    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Resource
    private LoanDelegator loanDelegator;
    @Autowired
    private LoanCoreDelegator loanCoreDelegator;

    @Override
    public OrderInfoResp getRepayPlan(RepayPlanReq req) {
        LendOrderExt lendOrderExt = this.getLendOrderExt(req);
        StageOrdersResp stageOrdersResp = loanDelegator.getOrdersInfo(lendOrderExt.getUid(), null, Lists.newArrayList(lendOrderExt.getOrderNo()), true);
        if (stageOrdersResp == null || CollectionUtils.isEmpty(stageOrdersResp.getOrdersInfoList()) || stageOrdersResp.getOrdersInfoList().size() > 1) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getCode(),
                    ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getMsg());
        }
        OrdersInfo ordersInfo = stageOrdersResp.getOrdersInfoList().get(0);
        List<OrdersInfo.PlanInfo> stagePlanBos = ordersInfo.getPlanInfoList();
        List<OrderPlanResp> orderPlansResp = Lists.newArrayList();
        String soldPayoff = null;
        Date soldPayoffTime = null;
        for (OrdersInfo.PlanInfo stagePlanBo : stagePlanBos) {
            int overDueDays = 0;
            if(StagePlanStatus.PAY_OFF.name().equals(stagePlanBo.getLendStatus())){
                overDueDays = DateUtil.getDiffDays(stagePlanBo.getRepaymentDate(),stagePlanBo.getRepaidAt());
            }else{
                overDueDays = DateUtil.getDiffDays(stagePlanBo.getRepaymentDate(),new Date());
            }
            OrderPlanResp orderPlanResp = OrderPlanResp
                    .builder()
                    .stagePlanNo(stagePlanBo.getStagePlanNo())//分期订单号
                    .stageNo(stagePlanBo.getStageNo())//第几期
                    .startDate(interestStartDate(stagePlanBo.getRepaymentDate()))//起息日
                    .amount(convert(stagePlanBo.getAmount()))//借款总金额
                    .principal(convert(stagePlanBo.getPrincipal()))//借款本金
                    .fee(convert(stagePlanBo.getFee()))//借款手续费
                    .warrantyFee(convert(stagePlanBo.getWarrantyFee()))//借款担保费
                    .interest(convert(stagePlanBo.getInterest()))//借款罚息
                    .lateFee(convert(stagePlanBo.getLateFee()))//借款滞纳金
                    .prepaymentFee(convert(stagePlanBo.getPrepaymentFee()))//借款提前结清违约金
                    .compoundInterest(convert(stagePlanBo.getCompoundInterest())) //应还复利
                    .amcFee(convert(stagePlanBo.getAmcFee()))
                    .repaymentDate(stagePlanBo.getRepaymentDate())//应还款日
                    .deductType(stagePlanBo.getDeductType())//扣款类型
                    .couponFeeDownAmount(convert(stagePlanBo.getCouponFeeDownAmount()))//优惠利息
                    .couponWarrantyFeeDownAmount(convert(stagePlanBo.getCouponWarrantyFeeDownAmount()))//优惠担保费
                    .exceedStatus(stagePlanBo.getExceedStatus())//逾期状态(M0~Mn)
                    .lendStatus(stagePlanBo.getLendStatus())//借款状态（LENDING  OVERDUE  PAY_OFF）
                    .overDueDays(Math.max(overDueDays,0))//逾期天数
                    .leftAmount(convert(stagePlanBo.getLeftAmount())) //待还金额
                    .leftPrincipal(convert(stagePlanBo.getLeftPrincipal())) //待还本金
                    .leftFee(convert(stagePlanBo.getLeftFee())) //待还手续费
                    .leftWarrantyFee(convert(stagePlanBo.getLeftWarrantyFee())) //待还担保费
                    .leftInterest(convert(stagePlanBo.getLeftInterest())) //待还罚息
                    .leftLateFee(convert(stagePlanBo.getLeftLateFee())) //待还滞纳金
                    .leftPrepaymentFee(convert(stagePlanBo.getLeftPrepaymentFee())) //待还提前结清违约金
                    .leftAmcFee(convert(stagePlanBo.getLeftAmcFee()))
                    .paidAmount(convert(stagePlanBo.getPaidAmount())) //已还总金额
                     //////新加字段 1
                    .paidPrincipal(convert(stagePlanBo.getPaidPrincipal())) //已还本金
                    .paidFee(convert(stagePlanBo.getPaidFee())) //已还手续费
                    .paidWarrantyFee(convert(stagePlanBo.getPaidWarrantyFee()))//已还担保费
                    .paidInterest(convert(stagePlanBo.getPaidInterest()))//已还罚息
                    .paidLateFee(convert(stagePlanBo.getPaidLateFee()))//已还滞纳金
                    .paidPrepaymentFee(convert(stagePlanBo.getPaidPrepaymentFee()))//已还提前结清违约金
                    .paidCompoundInterest(convert(stagePlanBo.getPaidCompound()))//已还复利
                    .paidAmcFee(convert(stagePlanBo.getPaidAmcFee()))
                    .schdTotRebateAmcFee(convert(stagePlanBo.getSchdTotRebateAmcFee()))
                    .leftRebateAmcFee(convert(stagePlanBo.getLeftRebateAmcFee()))
                    .rebatedAmcFee(convert(stagePlanBo.getRebatedAmcFee()))
                    .aheadRepayDayAmcFeeDownAmount(convert(stagePlanBo.getAheadRepayDayAmcFeeDownAmount()))
                    .couponAmcFeeDownAmount(convert(stagePlanBo.getCouponAmcFeeDownAmount()))
                    /////新加字段结束 1
                    .repaidAt(stagePlanBo.getRepaidAt()) //实际还款日
                    ////新加字段 2
                    .workOrderFeeDownAmount(convert(stagePlanBo.getWorkOrderFeeDownAmount())) //工单调减手续费金额
                    .workOrderWarrantyFeeDownAmount(convert(stagePlanBo.getWorkOrderWarrantyFeeDownAmount())) //工单调减保费金额
                    .workOrderInterestDownAmount(convert(stagePlanBo.getWorkOrderInterestDownAmount())) //工单调减罚息金额
                    .workOrderLateFeeDownAmount(convert(stagePlanBo.getWorkOrderLateFeeDownAmount())) //工单调减滞纳金金额
                    .handleTagType(stagePlanBo.getHandleTagType())
                    ////新加字段结束 2
                    .soldPayoff(stagePlanBo.getSoldPayoff())
                    .soldPayoffTime(stagePlanBo.getSoldPayoffTime())
                    .build();
            orderPlansResp.add(orderPlanResp);
            if(Objects.equals(stagePlanBo.getStageNo(), ordersInfo.getStage())){
                soldPayoff = stagePlanBo.getSoldPayoff();
                soldPayoffTime = stagePlanBo.getSoldPayoffTime();
            }
        }

        return OrderInfoResp
                .builder()
                .uid(ordersInfo.getUid()) //数禾UID
                .orderType(ordersInfo.getBusinessType()) //轻重资产类型 (API_ASSET | API_LIGHT)
                .accountNo(ordersInfo.getAccountNo())//账户号
                .bank(ordersInfo.getBank())//放款资方
                .assetId(ordersInfo.getAssetId())//放款资金包
                .businessType(ordersInfo.getBusinessType())//轻重资产类型 (API_ASSET | API_LIGHT)
                .cusOrderNo(ordersInfo.getCusOrderNo())//客户可见的订单号（21218603246440293）
                .exceedDay(ordersInfo.getExceedDay() == null ? 0 : ordersInfo.getExceedDay())//逾期天数
                .exceedStatus(ordersInfo.getExceedStatus())//逾期状态（M0~Mn）
                .feeRate(ordersInfo.getFeeRate())//月利率(0.02999167)
                .annualFeeRate(ordersInfo.getAnnualFeeRate())//年化费率（35.99）
                //.feeType(null)//算息方式
                .interestRate(ordersInfo.getInterestRate())//罚息利率
                .lateFeeRate(ordersInfo.getLateFeeRate())//滞纳金利率
                .lendCardId(ordersInfo.getLendCardId())//放款卡ID
                .lendStatus(ordersInfo.getLendStatus())//放款状态（LENDING OVERDUE PAY_OFF）
                .lendTime(ordersInfo.getCreatedAt())//放款时间
                .orderNo(ordersInfo.getOrderNo())//内部订单号
                .totalStage(ordersInfo.getStage())//订单期数
                ////////新加字段
                .startDate(ordersInfo.getFirstInterestDate())//启息日 TODO
                .totalAmount(convert(ordersInfo.getOrderAmount()))//订单总金额
                .principal(convert(ordersInfo.getPrincipal()))//订单本金
                .totalFee(convert(ordersInfo.getOrderFee()))//订单手续费
                .totalInterest(convert(ordersInfo.getOrderInterest()))//订单罚息
                .totalLateFee(convert(ordersInfo.getOrderLateFee()))//订单滞纳金
                .totalAmcFee(convert(ordersInfo.getOrderAmcFee()))
                .totalGuaranteeFee(convert(ordersInfo.getOrderWarrantyFee()))//订单担保费
                .leftAmount(convert(ordersInfo.getOrderLeftAmount()))//待还总金额
                .leftPrincipal(convert(ordersInfo.getOrderLeftPrincipal()))//待还本金
                .leftFee(convert(ordersInfo.getOrderLeftFee()))//待还手续费
                .leftInterest(convert(ordersInfo.getOrderLeftInterest()))//待还罚息
                .leftLateFee(convert(ordersInfo.getOrderLeftLateFee()))//待还滞纳金
                .leftWarrantyFee(convert(ordersInfo.getOrderLeftWarrantyFee()))//待还担保费
                .leftAmcFee(convert(ordersInfo.getOrderLeftAmcFee()))
                .paidAmount(convert(ordersInfo.getOrderAmount()) - convert(ordersInfo.getOrderLeftAmount()))//已还总金额
                .paidPrincipal(convert(ordersInfo.getPrincipal()) - convert(ordersInfo.getOrderLeftPrincipal()))//已还本金
                .paidFee(convert(ordersInfo.getOrderFee()) - convert(ordersInfo.getOrderLeftFee()))//已还手续费
                .paidInterest(convert(ordersInfo.getOrderInterest()) - convert(ordersInfo.getOrderLeftInterest()))//已还罚息
                .paidLateFee(convert(ordersInfo.getOrderLateFee()) - convert(ordersInfo.getOrderLeftLateFee()))//已还滞纳金
                .paidWarrantyFee(convert(ordersInfo.getOrderWarrantyFee()) - convert(ordersInfo.getOrderLeftWarrantyFee()))//已还担保费
                .paidAmcFee(convert(ordersInfo.getOrderAmcFee()) - convert(ordersInfo.getOrderLeftAmcFee()))
                //////新加字段 结束
                .snapShot(ordersInfo.getSnapshot() != null? JSON.toJSONString(ordersInfo.getSnapshot()):null)
                .originalEarlySettleFee(0)
                .discountedEarlySettleFee(0).earlySettleAmount(0)
                .plans(orderPlansResp)
                .settleDate(ordersInfo.getSettleDate())
                .firstInterestDate(ordersInfo.getFirstInterestDate())
                .soldTo(ordersInfo.getSoldTo())
                .soldTime(ordersInfo.getSoldTime())
                .productGroupCd(ordersInfo.getProductGroupCd())
                .productCd(ordersInfo.getProductCd())
                .soldPayoff(soldPayoff)
                .soldPayoffTime(soldPayoffTime)
                .whetherAmc(ordersInfo.getWhetherAmc())
                .amcCompany(ordersInfo.getAmcCompany())
                .build();
    }

    @Override
    public OrderInfoResp getRepayPlanV2(RepayPlanReq req) {
        LendOrderExt lendOrderExt = this.getLendOrderExt(req);
        final String businessType = lendOrderExt.getBusinessType();
        // 轻资产走防腐层聚合
        if (ApiBusinessTypeEnum.API_LIGHT.name().equals(businessType)) {
            return this.getRepayPlan(req);
        }
        // 重资产直接查新核心
        final LoanInfoNewItemFeignV2 loanInfo = loanCoreDelegator.tnqBill(lendOrderExt.getUid(), lendOrderExt.getOrderNo(), true);
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getCode(),
                    ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getMsg());
        }
        // 分期计划映射
        List<OrderPlanResp> orderPlansResp = this.convertOrderPlanResp(loanInfo);
        // 订单映射
        return this.convertOrderInfoResp(loanInfo, orderPlansResp);
    }

    /**
     * 分期计划映射
     *
     * @param loanInfo
     * @return
     */
    private List<OrderPlanResp> convertOrderPlanResp(LoanInfoNewItemFeignV2 loanInfo) {
        List<OrderPlanResp> orderPlansResp = Lists.newArrayList();
        final List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        for (LoanTermNewItemFeignV2 termInfo : termList) {
            OrderPlanResp orderPlanResp = new OrderPlanResp();
            orderPlanResp.setStageNo(Integer.valueOf(termInfo.getTermNo()));
            orderPlanResp.setStagePlanNo(termInfo.getTermId());
            orderPlanResp.setExceedStatus(termInfo.getExceedStatus());
            orderPlanResp.setRepaidAt(termInfo.getPaidOutTime());
            orderPlanResp.setRepaymentDate(termInfo.getPmtDueDate());
            orderPlanResp.setLendStatus(this.termStatus2StagePlanStatus(termInfo.getTermStatus().name(), termInfo.getHandleTagType(), termInfo.getProcessTagType(), termInfo.getPayFlag()));
            orderPlanResp.setDeductType(termInfo.getDeductType());
            orderPlanResp.setAmount(LoanInfoMapping.getTermSchdTotalAmt(termInfo));
            orderPlanResp.setLeftAmount(LoanInfoMapping.getTermLeftAmt(termInfo));
            orderPlanResp.setPaidAmount(LoanInfoMapping.getTermPaidAmt(termInfo));
            orderPlanResp.setAdjustAmount(LoanInfoMapping.getTermAdjAmt(termInfo));
            orderPlanResp.setPrincipal(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.PRINCIPAL, termInfo));
            orderPlanResp.setLeftPrincipal(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.PRINCIPAL, termInfo));
            orderPlanResp.setPaidPrincipal(LoanInfoMapping.getBnpPaidAmt(BnpTypeEnum.PRINCIPAL, termInfo));
            orderPlanResp.setAdjustPrincipal(LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.PRINCIPAL, termInfo));
            orderPlanResp.setFee(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.INTEREST, termInfo));
            orderPlanResp.setLeftFee(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.INTEREST, termInfo));
            orderPlanResp.setPaidFee(LoanInfoMapping.getBnpPaidAmt(BnpTypeEnum.INTEREST, termInfo));
            orderPlanResp.setAdjustFee(LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.INTEREST, termInfo));
            orderPlanResp.setLateFee(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.LATE_FEE, termInfo));
            orderPlanResp.setLeftLateFee(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.LATE_FEE, termInfo));
            orderPlanResp.setPaidLateFee(LoanInfoMapping.getBnpPaidAmt(BnpTypeEnum.LATE_FEE, termInfo));
            orderPlanResp.setAdjustLateFe(LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.LATE_FEE, termInfo));
            orderPlanResp.setInterest(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.PENALTY, termInfo));
            orderPlanResp.setLeftInterest(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.PENALTY, termInfo));
            orderPlanResp.setPaidInterest(LoanInfoMapping.getBnpPaidAmt(BnpTypeEnum.PENALTY, termInfo));
            orderPlanResp.setAdjustInterest(LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.PENALTY, termInfo));
            orderPlanResp.setWarrantyFee(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.GUARANTEE_FEE, termInfo));
            orderPlanResp.setLeftWarrantyFee(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.GUARANTEE_FEE, termInfo));
            orderPlanResp.setPaidWarrantyFee(LoanInfoMapping.getBnpPaidAmt(BnpTypeEnum.GUARANTEE_FEE, termInfo));
            orderPlanResp.setAdjustWarrantyFee(LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.GUARANTEE_FEE, termInfo));
            orderPlanResp.setPrepaymentFee(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.ADV_SETTLE_FEE, termInfo));
            orderPlanResp.setLeftPrepaymentFee(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.ADV_SETTLE_FEE, termInfo));
            orderPlanResp.setPaidPrepaymentFee(LoanInfoMapping.getBnpPaidAmt(BnpTypeEnum.ADV_SETTLE_FEE, termInfo));
            orderPlanResp.setAdjustPrepaymentFee(LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.ADV_SETTLE_FEE, termInfo));
            orderPlanResp.setCompoundInterest(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.COMPOUND, termInfo));
            orderPlanResp.setLeftCompoundInterest(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.COMPOUND, termInfo));
            orderPlanResp.setPaidCompoundInterest(LoanInfoMapping.getBnpPaidAmt(BnpTypeEnum.COMPOUND, termInfo));
            orderPlanResp.setAdjustCompoundInterest(LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.COMPOUND, termInfo));
            orderPlanResp.setCouponFeeDownAmount(this.convert(termInfo.getCoupInt()));
            orderPlanResp.setCouponWarrantyFeeDownAmount(this.convert(termInfo.getCoupGuarFee()));
            orderPlanResp.setOverDueDays(IntegerUtil.nullToZeroInt(termInfo.getOverDueDays()));
            orderPlanResp.setStartDate(interestStartDate(termInfo.getPmtDueDate()));
            orderPlanResp.setHandleTagType(termInfo.getHandleTagType());
            orderPlanResp.setSoldPayoff(termInfo.getSoldPayoff());
            orderPlanResp.setSoldPayoffTime(termInfo.getSoldPayoffTime());
            orderPlanResp.setPayFlag(termInfo.getPayFlag());
            orderPlansResp.add(orderPlanResp);
        }
        return orderPlansResp;
    }

    /**
     * 起息日: 以还款日减一个月加一天为本期的按月计息的起息日
     *
     * @param repaymentAt
     * @return
     */
    private Date interestStartDate(Date repaymentAt) {
        LocalDate interestStartDate = repaymentAt.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
                .plusMonths(-1)
                .plusDays(1);
        return Date.from(interestStartDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 分期状态映射
     *
     * @param status
     * @param handleTagType
     * @param processTagType
     * @param payFlag
     * @return
     */
    private String termStatus2StagePlanStatus(String status, String handleTagType, String processTagType, String payFlag) {
        return Optional.ofNullable(status).map((s) -> {
            TermStatusEnum termStatusEnum = TermStatusEnum.valueOf(s);
            switch (termStatusEnum) {
                case U:
                case X:
                case O:
                    if (AssetTagEnum.SOLD_LOAN_CORE.getTagType().equals(handleTagType)) {
                        return StageOrderStatus.SOLD.name();
                    } else {
                        if (AssetTagEnum.PRE_SOLD_LOAN_CORE.getTagType().equals(processTagType)) {
                            return StageOrderStatus.WRITE_OFF.name();
                        }
                        if (Indicator.Y.name().equals(payFlag)) {
                            return StagePlanStatus.THIRD_PAYING.name();
                        }
                        return StagePlanStatus.LENDING.name();
                    }
                case S:
                case A:
                    return StagePlanStatus.PAY_OFF.name();
                case R:
                    return StagePlanStatus.FAILED.name();
                default:
                    return null;
            }
        }).orElse(null);
    }

    /**
     * 订单信息映射
     *
     * @param loanInfo
     * @param orderPlansResp
     * @return
     */
    private OrderInfoResp convertOrderInfoResp(LoanInfoNewItemFeignV2 loanInfo, List<OrderPlanResp> orderPlansResp) {
        OrderInfoResp orderInfoResp = new OrderInfoResp();
        orderInfoResp.setUid(loanInfo.getUid());
        orderInfoResp.setOrderType(loanInfo.getBusinessType());
        orderInfoResp.setBank(loanInfo.getBank());
        orderInfoResp.setAssetId(loanInfo.getAssetId());
        orderInfoResp.setBusinessType(loanInfo.getBusinessType());
        orderInfoResp.setCusOrderNo(loanInfo.getCusOrderNo());
        orderInfoResp.setExceedDay(Optional.ofNullable(loanInfo.getOverDueDays()).orElse(0));
        orderInfoResp.setExceedStatus(loanInfo.getExceedStatus());
        orderInfoResp.setAnnualFeeRate(loanInfo.getInterestRate());
        orderInfoResp.setFeeType(loanInfo.getCalculationMethod());
        orderInfoResp.setInterestRate(loanInfo.getPenRate());
        orderInfoResp.setLendCardId(loanInfo.getBankCardId());
        orderInfoResp.setLendStatus(loanInfo.getLendStatus());
        orderInfoResp.setLendTime(loanInfo.getApplyTime());
        orderInfoResp.setOrderNo(loanInfo.getBillNo());

        orderInfoResp.setPlans(orderPlansResp);
        orderInfoResp.setDiscountedEarlySettleFee(this.convert(loanInfo.getSettleReduceAmount()));
        orderInfoResp.setTotalStage(loanInfo.getLoanTerm());
        orderInfoResp.setSettleDate(loanInfo.getPaidOutDate());
        orderInfoResp.setFirstInterestDate(loanInfo.getWithdrawDate());
        orderInfoResp.setSoldTo(loanInfo.getHandleSoldTo());
        if (AssetTagEnum.SOLD_LOAN_CORE.getTagType().equals(loanInfo.getHandleTagType())) {
            orderInfoResp.setSoldTime(loanInfo.getHandleTagTime());
        }
        orderInfoResp.setProductGroupCd(loanInfo.getProductGroupCd());
        orderInfoResp.setProductCd(loanInfo.getProductCd());
        orderInfoResp.setGuaranteeCompany(loanInfo.getGuaranteeCompany());
        orderInfoResp.setGuaranteeCreditCode(loanInfo.getGuaranteeCreditCode());
        int totalAmount = 0, totalGuaranteeFee = 0, totalFee = 0, totalLateFee = 0, totalInterest = 0, totalPrepaymentFee = 0, paidNo = 0;
        String payFlag = Indicator.N.name();
        for (OrderPlanResp orderPlanResp : orderPlansResp) {
            totalAmount += orderPlanResp.getAmount();
            totalGuaranteeFee += orderPlanResp.getWarrantyFee();
            totalFee += orderPlanResp.getFee();
            totalLateFee += orderPlanResp.getLateFee();
            totalInterest += orderPlanResp.getInterest();
            totalPrepaymentFee = orderPlanResp.getPrepaymentFee();
            if (StagePlanStatus.PAY_OFF.name().equals(orderPlanResp.getLendStatus())) {
                paidNo++;
            }
            if(Objects.equals(orderPlanResp.getStageNo(), loanInfo.getLoanTerm())){
                orderInfoResp.setSoldPayoff(orderPlanResp.getSoldPayoff());
                orderInfoResp.setSoldPayoffTime(orderPlanResp.getSoldPayoffTime());
            }
            if (Indicator.Y.name().equals(orderPlanResp.getPayFlag())) {
                payFlag = Indicator.Y.name();
            }
        }
        orderInfoResp.setPayFlag(payFlag);
        orderInfoResp.setTotalAmount(totalAmount);
        orderInfoResp.setPaidAmount(LoanInfoMapping.getLoanPaidAmt(loanInfo));
        orderInfoResp.setLeftAmount(LoanInfoMapping.getLoanLeftAmt(loanInfo));

        orderInfoResp.setPrincipal(this.convert(loanInfo.getLoanPrin()));
        orderInfoResp.setLeftPrincipal(LoanInfoMapping.getLoanLeftAmt(BnpTypeEnum.PRINCIPAL, loanInfo));
        orderInfoResp.setPaidPrincipal(LoanInfoMapping.getLoanPaidAmt(BnpTypeEnum.PRINCIPAL, loanInfo));

        orderInfoResp.setTotalFee(totalFee);
        orderInfoResp.setLeftFee(LoanInfoMapping.getLoanLeftAmt(BnpTypeEnum.INTEREST, loanInfo));
        orderInfoResp.setPaidFee(LoanInfoMapping.getLoanPaidAmt(BnpTypeEnum.INTEREST, loanInfo));

        orderInfoResp.setTotalGuaranteeFee(totalGuaranteeFee);
        orderInfoResp.setLeftWarrantyFee(LoanInfoMapping.getLoanLeftAmt(BnpTypeEnum.GUARANTEE_FEE, loanInfo));
        orderInfoResp.setPaidWarrantyFee(LoanInfoMapping.getLoanPaidAmt(BnpTypeEnum.GUARANTEE_FEE, loanInfo));


        orderInfoResp.setTotalInterest(totalInterest);
        orderInfoResp.setLeftInterest(LoanInfoMapping.getLoanLeftAmt(BnpTypeEnum.PENALTY, loanInfo));
        orderInfoResp.setPaidInterest(LoanInfoMapping.getLoanPaidAmt(BnpTypeEnum.PENALTY, loanInfo));


        orderInfoResp.setTotalLateFee(totalLateFee);
        orderInfoResp.setLeftLateFee((LoanInfoMapping.getLoanLeftAmt(BnpTypeEnum.LATE_FEE, loanInfo)));
        orderInfoResp.setPaidLateFee((LoanInfoMapping.getLoanPaidAmt(BnpTypeEnum.LATE_FEE, loanInfo)));

        orderInfoResp.setTotalPrepaymentFee(totalPrepaymentFee);
        orderInfoResp.setLeftPrepaymentFee(LoanInfoMapping.getLoanPaidAmt(BnpTypeEnum.ADV_SETTLE_FEE, loanInfo));
        orderInfoResp.setPaidPrepaymentFee(LoanInfoMapping.getLoanPaidAmt(BnpTypeEnum.ADV_SETTLE_FEE, loanInfo));
        orderInfoResp.setTermNo(loanInfo.getTermNo());
        orderInfoResp.setPaidNo(paidNo);
        return orderInfoResp;
    }

    /**
     * 根据入参获取订单信息
     *
     * @param req
     * @return
     */
    private LendOrderExt getLendOrderExt(RepayPlanReq req) {
        LendOrderExt lendOrderExt = null;
        if (StringUtils.isNotBlank(req.getOrderNo())) {
            lendOrderExt = lendOrderExtWrapMapper.queryExtByOrderNo(req.getOrderNo());
        } else {
            lendOrderExt = lendOrderExtWrapMapper.queryExtBySerialAndChannel(req.getSerial(), req.getChannel());
        }
        if (lendOrderExt == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NO_PLAN.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NO_PLAN.getMsg());
        }
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("lendOrderExt", lendOrderExt);
        return lendOrderExt;
    }

    private int convert(Integer fee) {
        return fee == null ? 0 : fee.intValue();
    }

    /**
     * 处理出让结清分期计划
     * @param planResp 包含订单信息和支付详情的响应对象
     */
    @Override
    public void dealSoldPayOffPlanResp(OrderPlanResp planResp) {
        // 应还 = 应还本金 + 其他费用已还
        Integer amount  = planResp.getPrincipal() + planResp.getPaidFee() + planResp.getPaidWarrantyFee() + planResp.getPaidInterest() + planResp.getPaidLateFee() + planResp.getPaidPrepaymentFee() + planResp.getPaidCompoundInterest();
        planResp.setAmount(amount);
        planResp.setFee(planResp.getPaidFee());
        planResp.setWarrantyFee(planResp.getPaidWarrantyFee());
        planResp.setInterest(planResp.getPaidInterest());
        planResp.setLateFee(planResp.getPaidLateFee());
        planResp.setPrepaymentFee(planResp.getPaidPrepaymentFee());
        planResp.setCompoundInterest(planResp.getPaidCompoundInterest());

        planResp.setLeftAmount(0);
        planResp.setLeftPrincipal(0);
        planResp.setLeftInterest(0);
        planResp.setLeftFee(0);
        planResp.setLeftPrepaymentFee(0);
        planResp.setLeftWarrantyFee(0);
        planResp.setLeftLateFee(0);
        planResp.setLeftCompoundInterest(0);

        planResp.setPaidAmount(amount);
        planResp.setPaidPrincipal(planResp.getPrincipal());
    }
}
