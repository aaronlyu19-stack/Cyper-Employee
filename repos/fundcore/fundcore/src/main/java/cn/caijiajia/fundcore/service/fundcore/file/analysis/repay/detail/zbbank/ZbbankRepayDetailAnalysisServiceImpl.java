package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.zbbank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.AbstractRepayDetailAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve.IRepayDetailResolveService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.insure.common.constant.StageOrderStatus.LENDING;
import static cn.caijiajia.insure.common.constant.StageOrderStatus.PAY_OFF;
import static cn.caijiajia.loanutil.enums.BankEnum.ZBBANK;

/**
 * 众邦银行代偿后还款分期信息解析
 *
 * @author admin
 */
@Slf4j
@Service
@SupportBank(ZBBANK)
public class ZbbankRepayDetailAnalysisServiceImpl extends AbstractRepayDetailAnalysisService implements IRepayDetailResolveService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private Configs configs;

    private static final String SPLIT_SYMBOL = "#";
    private static final String SYMBOL = "|@|";
    private static final String FIRST_FLAG = "firstFlag";

    private static final int TWO = 2;

    /**
     * 1：待还款，2：正常还款，3：部分还款，4：逾期还款，5：逾期部分还款，6：提前结清，10：其他
     */
    private static final String NON_PAYMENT = "1";
    private static final String NORMAL_PAYMENT = "2";
    private static final String PART_PAYMENT = "3";
    private static final String OVERDUE_PAYMENT = "4";
    private static final String OVERDUE_PART_PAYMENT = "5";
    private static final String SETTLE_ADVANCE_PAYMENT = "6";
    private static final String OTHER_PAYMENT = "10";


    @Override
    public List<String> getStagePlans(Date execDt) {
        // 部分还款,逾期后部分还款 不推送
        List<StagePlan> stagePlans;
        //第一次要给之前全量数据
        Map<String, Object> objectMap = configs.getBankProperties().get(ZBBANK.name());
        if (MapUtils.isNotEmpty(objectMap) && (Boolean) objectMap.getOrDefault(FIRST_FLAG, false)) {
            stagePlans = getSpecificStageOrderNoAndStageNo(objectMap);
        } else {
            stagePlans = getRepayPlan(execDt);
        }
        return stagePlans.stream().map(plan -> plan.getStageOrderNo() + SPLIT_SYMBOL + plan.getStageNo())
                .collect(Collectors.toList());
    }

    /**
     * 指定的订单和其次（By 配置）
     *
     * @param objectMap 配置对象
     * @return 查询范围：1.指定时间内，应还未还（逾期未还）；2.指定时间内，已还
     */
    private List<StagePlan> getSpecificStageOrderNoAndStageNo(Map<String, Object> objectMap) {
        Date beginDate = getDate(objectMap.get("repayDetailBeginDate"));
        Date endDate = getDate(objectMap.get("repayDetailEndDate"));
        StagePlanExample stagePlanExample = new StagePlanExample();
        StagePlanExample.Criteria stagePlanCriteria = stagePlanExample.createCriteria();
        stagePlanCriteria.andRepayDateLessThanOrEqualTo(endDate);
        Optional.ofNullable(beginDate).ifPresent(stagePlanCriteria::andRepayDateGreaterThanOrEqualTo);
        stagePlanCriteria.andFundEqualTo(ZBBANK.name())
                .andHbStatusEqualTo(StagePlanStatusEnum.LENDING.name());
        // 应还未还（逾期未还）
        List<StagePlan> dueRepayButNotRepayPlans = stagePlanService.selectByExample(stagePlanExample);

        stagePlanExample = new StagePlanExample();
        StagePlanExample.Criteria repaidStagePlanCriteria = stagePlanExample.createCriteria();
        Optional.ofNullable(beginDate).ifPresent(repaidStagePlanCriteria::andHbRepaidTimeGreaterThanOrEqualTo);
        repaidStagePlanCriteria.andHbRepaidTimeLessThanOrEqualTo(endDate);
        repaidStagePlanCriteria.andFundEqualTo(ZBBANK.name())
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andFundStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name());
        // 已还
        List<StagePlan> repaidPlans = stagePlanService.selectByExample(stagePlanExample);

        List<StagePlan> specificPlanList = new ArrayList<>();
        specificPlanList.addAll(dueRepayButNotRepayPlans);
        specificPlanList.addAll(repaidPlans);

        return specificPlanList;
    }

    private Date getDate(Object configDate) {
        if (Objects.isNull(configDate)) {
            return null;
        }
        String dateStr = String.valueOf(configDate);
        return DateUtils.stringToDate(dateStr, DateStyle.YYYY_MM_DD_HH_MM_SS);
    }


    /**
     * 获取需要上传给资方的数据
     *
     * <p>
     * 1. 还款日未还（逾期未还）
     * repay_date < 昨天
     * and hb_repaid_time is null
     * and fund = 'ZBBANK'
     * and hb_status = 'LENDING'
     * <p>
     * 2. 前一天发生还款的
     * hb_repaid_time = 昨天
     * and fund_status = 'PAY_OFF'
     * and fund = 'ZBBANK'
     * and hb_status = 'PAY_OFF'
     * </p>
     */
    private List<StagePlan> getRepayPlan(Date execDate) {

        // 逾期未还的分期
        List<StagePlan> unpaidStagePlanList = getOverUnPaidStagePlan(execDate);
        // 前一日发生的还款行为
        List<StagePlan> paidStagePlanList = getPaidStagePlan(execDate);

        List<StagePlan> stagePlanList = new ArrayList<>();
        stagePlanList.addAll(unpaidStagePlanList);
        stagePlanList.addAll(paidStagePlanList);
        return stagePlanList;
    }

    /**
     * 逾期未还的分期
     *
     * <p>
     * 还款日未还（逾期未还）
     * repay_date < 昨天
     * and hb_repaid_time is null
     * and fund = 'ZBBANK'
     * and hb_status = 'LENDING'
     * </p>
     *
     * @param execDate 执行时间
     * @return 逾期未还的分期
     */
    private List<StagePlan> getOverUnPaidStagePlan(Date execDate) {
        Date zeroAtThatDay = cn.caijiajia.fundcore.util.DateUtils.atZeroOfDay(execDate);
        StagePlanExample unpaid = new StagePlanExample();
        unpaid.createCriteria().andRepayDateLessThan(zeroAtThatDay)
                .andHbRepaidTimeIsNull()
                .andHbStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andFundEqualTo(ZBBANK.name());

        return stagePlanService.selectByExample(unpaid);
    }


    /**
     * 前一日发生的所有还款行为
     * <p>
     * 前一天发生还款的
     * hb_repaid_time = 昨天
     * and fund_status = 'PAY_OFF'
     * and fund = 'ZBBANK'
     * and hb_status = 'PAY_OFF'
     * </p>
     *
     * @param execDate 执行时间
     * @return 前一日发生的所有还款行为分期
     */
    private List<StagePlan> getPaidStagePlan(Date execDate) {
        Date startDate = DateUtils.atZeroOfDay(execDate);
        Date nextDate = DateUtils.addDay(execDate, 1);
        Date endDate = DateUtils.atZeroOfDay(nextDate);
        StagePlanExample paid = new StagePlanExample();
        paid.createCriteria()
                .andHbRepaidTimeGreaterThanOrEqualTo(startDate)
                .andHbRepaidTimeLessThan(endDate)
                .andFundStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andFundEqualTo(ZBBANK.name());

        return stagePlanService.selectByExample(paid);
    }

    /**
     * 代偿回购后还款的
     *
     * <p>
     * hb_repaid_time = 昨天
     * and fund_status = 'PAY_OFF'
     * and fund = 'ZBBANK'
     * and is_margin = 1
     * </p>
     *
     * @param execDate 执行时间
     * @return 代偿回购后还款的分期
     */
    private List<StagePlan> getRepayAfterBuybackStagePlan(Date execDate) {
        Date startDate = DateUtils.atZeroOfDay(execDate);
        Date nextDate = DateUtils.addDay(execDate, 1);
        Date endDate = DateUtils.atZeroOfDay(nextDate);
        StagePlanExample repayAfterBuyback = new StagePlanExample();
        repayAfterBuyback.createCriteria()
                .andHbRepaidTimeGreaterThanOrEqualTo(startDate)
                .andHbRepaidTimeLessThan(endDate)
                .andFundEqualTo(ZBBANK.name())
                .andFundStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andIsMarginEqualTo(Boolean.TRUE);

        return stagePlanService.selectByExample(repayAfterBuyback);
    }

    @Override
    public String analysis(String bank, String orderPlusStageNo) {

        try {
            String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
            if (orderAndStage.length != TWO) {
                throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
            }
            // 订单号
            String stageOrderNo = orderAndStage[0];
            // 还款计划期号
            int stageNo = Integer.parseInt(orderAndStage[1]);

            // 订单信息
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
            // repay_plan
            RepayPlanItemBo repayPlan = repayPlanService.getRepayPlan(order.getId().longValue(), stageNo);
            // stage_plan
            StagePlan stagePlan = stagePlanService.getStagePlanByStage(stageOrderNo, stageNo);

            StringBuilder sb = new StringBuilder();
            // 借据号
            sb.append(order.getLoanReceiptNo()).append(SYMBOL);
            // 期序
            sb.append(repayPlan.getStageNo()).append(SYMBOL);
            // 贷款总本金
            sb.append(getPublicAmount(order.getAmount())).append(SYMBOL);
            // 前置费用
            sb.append("0.00").append(SYMBOL);
            // 应还日期
            sb.append(DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYYMMDD)).append(SYMBOL);
            // 实还日期
            String actualRepayDate = DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD);
            if (Objects.isNull(actualRepayDate)) {
                sb.append(SYMBOL);
            } else {
                sb.append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD)).append(SYMBOL);
            }
            // 应还本金
            sb.append(getPublicAmount(repayPlan.getDuePrincipal())).append(SYMBOL);
            // 应还利息
            sb.append(getPublicAmount(repayPlan.getDueInterest())).append(SYMBOL);
            // 区分还款数据和逾期数据
            if (Objects.equals(stagePlan.getHbStatus(), PAY_OFF.name())) {
                compactPaidPlan(sb, repayPlan);
            } else {
                compactOverDueUnpaidPlan(sb, repayPlan);
            }
            // 还款类型
            sb.append(getRepayType(stagePlan)).append(SYMBOL);
            return sb.toString();
        } catch (Exception e) {
            return null;
        }
    }


    /**
     * 拼装已还数据
     *
     * @param sb        已拼接字符串
     * @param repayPlan 还款计划
     */
    private void compactPaidPlan(StringBuilder sb, RepayPlanItemBo repayPlan) {
        //实还成分
        Integer actualPrincipal = Optional.ofNullable(repayPlan.getActualRepaidPrincipal()).orElse(0);
        Integer actualInterest = Optional.ofNullable(repayPlan.getActualRepaidInterest()).orElse(0);
        // 实还总金额 = max(客账该期实还总金额,（资账该期实还本金+资账该期实还利息）)
        Integer actualTotal = Optional.ofNullable(repayPlan.getActualRepaidTotalAmount()).orElse(0);
        // 实还本息外费用 = max( 客账该期实还总金额-（资账该期实还本金+资账该期实还利息）,0)
        //实还本息外费用= 实还总金额 - 实还本金 - 实还利息
        Integer actualFee = actualTotal - actualPrincipal - actualInterest;

        //================================== 应还成分start ==================================
        // 应还本息外费用 = max( 客账该期应还总金额-（资账该期应还本金+资账该期应还利息）,0)
        sb.append(getPublicAmount(actualFee)).append(SYMBOL);
        // 应还总金额 = max(客账该期应还总金额,（资账该期应还本金+资账该期应还利息）)
        sb.append(getPublicAmount(actualTotal)).append(SYMBOL);
        //================================== 应还成分end ==================================

        //================================== 实还成分start ==================================
        // 实还本金（单位:元）
        sb.append(getPublicAmount(actualPrincipal)).append(SYMBOL);
        // 实还利息（单位:元）
        sb.append(getPublicAmount(actualInterest)).append(SYMBOL);
        sb.append(getPublicAmount(actualFee)).append(SYMBOL);
        // 实还总金额 = max(客账该期实还总金额,（资账该期实还本金+资账该期实还利息）)
        sb.append(getPublicAmount(actualTotal)).append(SYMBOL);
        //================================== 实还成分end ==================================

        //================================== 剩余未还成分start ==================================
        // 剩余应还本金 = 应还本金 - 实还本金
        sb.append("0.00").append(SYMBOL);
        // 剩余应还利息 = 应还利息 - 实还利息
        sb.append("0.00").append(SYMBOL);
        // 剩余应还本息外费用 = 应还本息外费用 - 实还本息外费用
        sb.append("0.00").append(SYMBOL);
        // 剩余应还总金额 = 应还总金额 - 实还总金额
        sb.append("0.00").append(SYMBOL);
        //================================== 剩余未还成分end ==================================
    }

    /**
     * 逾期数据
     *
     * @param sb        已拼接字符串
     * @param repayPlan 还款计划
     */
    private void compactOverDueUnpaidPlan(StringBuilder sb, RepayPlanItemBo repayPlan) {
        // 应还本息外费用 = max(客账该期应还总金额-（资账该期应还本金+资账该期应还利息）,0)
        sb.append("0.00").append(SYMBOL);
        // 应还总金额 = max(客账该期应还总金额,（资账该期应还本金+资账该期应还利息）)
        sb.append(getPublicAmount(repayPlan.getDuePrincipal() + repayPlan.getDueInterest())).append(SYMBOL);

        // 实还本金（单位:元）
        sb.append("0.00").append(SYMBOL);
        // 实还利息（单位:元）
        sb.append("0.00").append(SYMBOL);
        sb.append("0.00").append(SYMBOL);
        // 实还总金额
        sb.append("0.00").append(SYMBOL);
        // 剩余应还本金 = 应还本金
        sb.append(getPublicAmount(repayPlan.getDuePrincipal())).append(SYMBOL);
        // 剩余应还利息 = 应还利息 - 实还利息
        sb.append(getPublicAmount(repayPlan.getDueInterest())).append(SYMBOL);
        // 剩余应还本息外费用 = 应还本息外费用 - 实还本息外费用
        sb.append("0.00").append(SYMBOL);
        // 剩余应还总金额 = 应还总金额 - 实还总金额
        sb.append(getPublicAmount(Optional.ofNullable(repayPlan.getDueTotalAmount()).orElse(0))).append(SYMBOL);
    }

    /**
     * 1：待还款，2：正常还款，3：部分还款，4：逾期还款，5：逾期部分还款，6：提前结清，10：其他
     * 部分还款不推，逾期后部分还款不推送
     *
     * @param stagePlan 还款计划
     * @return 资方所需还款类型
     */
    private String getRepayType(StagePlan stagePlan) {

        String fundStatus = stagePlan.getFundStatus();
        String hbStatus = stagePlan.getHbStatus();

        // 1：待还款
        if (Objects.equals(hbStatus, LENDING.name())) {
            return NON_PAYMENT;
        }

        Date repayDate = stagePlan.getRepayDate();
        Date fundRepaidTime = stagePlan.getFundRepaidTime();
        Date hbRepaidTime = stagePlan.getHbRepaidTime();

        Date agreedRepayDateZero = DateUtils.atZeroOfDay(repayDate);
        Date fundRepaidTimeZero = DateUtils.atZeroOfDay(fundRepaidTime);
        Date hbRepaidTimeZero = DateUtils.atZeroOfDay(hbRepaidTime);

        // 2：正常还款
        if (Objects.equals(fundStatus, PAY_OFF.name())
                && Objects.equals(hbStatus, PAY_OFF.name())
                && Objects.equals(agreedRepayDateZero, hbRepaidTimeZero)) {
            return NORMAL_PAYMENT;
        }

        // 4：逾期还款 （注：部分还款hold账不推资方，所以逾期后还款的分期状态一定是结清）
        if (Objects.equals(fundStatus, PAY_OFF.name())
                && Objects.equals(hbStatus, PAY_OFF.name())
                && hbRepaidTimeZero.after(agreedRepayDateZero)) {
            return OVERDUE_PAYMENT;
        }

        // 6：提前结清 (注：提前还款hold账不推，到还款日定时推送，所以提前还款的只能是提前结清)
        if (Objects.equals(fundStatus, PAY_OFF.name())
                && Objects.equals(hbStatus, PAY_OFF.name())
                && fundRepaidTimeZero.before(agreedRepayDateZero)) {
            return SETTLE_ADVANCE_PAYMENT;
        }

        // 10：其他
        return OTHER_PAYMENT;
    }

    private String getPublicAmount(Integer amount) {
        if (amount == null) {
            return "0.00";
        }
        BigDecimal decimal = new BigDecimal(amount).movePointLeft(2);
        BigDecimal zero = new BigDecimal("0.00");
        return decimal.max(zero).toString();
    }
}
