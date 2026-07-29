package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.mucfc;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.LoanIncomeInfoLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.LoanIncomeInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.AbstractRepayAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 还款文件
 *
 * @Author huxueqiang
 * @Date 2019-08-27 16:38
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.MUCFC)
public class MucfcRepayGenerateService extends AbstractRepayAnalysisService {

    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private Configs configs;
    @Autowired
    private LoanIncomeInfoService loanIncomeInfoService;

    @Override
    public String analysis(String bank, String orderPlusStageNo) {
        String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
        if (orderAndStage.length != 2) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }
        //是否代偿
        boolean isMargin = false;
        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 还款计划期号
        int stageNo = Integer.parseInt(orderAndStage[1]);
        // 还款计划
        StagePlan plan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (plan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }
        // 订单
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        List<LoanIncomeInfoLog> loanIncomeInfoLogList = loanIncomeInfoService.queryIncomeInfoByOrderNoAndStageNo(plan.getStageOrderNo(), plan.getStageNo());
        if (StagePlanStatusEnum.LENDING.toString().equals(plan.getHbStatus()) && StagePlanStatusEnum.LENDING.toString().equals(plan.getFundStatus())) {
            isMargin = true;
        }
        if (CollectionUtils.isEmpty(loanIncomeInfoLogList) && isMargin == false) {
            log.warn("没有入账记录,orderNo:{},stageNo:{}", plan.getStageOrderNo(), plan.getStageNo());
            throw new CjjServerException();
        }
        Integer compensateDays = configs.getFundcoreRepayGracePeriod().get(BankEnum.MUCFC.toString());

        //优先判断查询出来的还款计划的还款是否是在宽限期内还款
        boolean isCompensateRepay = decideIsCompensateRepay(compensateDays, plan);

        // 获取所有信息
        List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);

        //查询所有资方状态是lending的
        List<StagePlan> fundLengingList = stagePlanList.stream().filter(p -> {
            if (StagePlanStatusEnum.LENDING.toString().equals(p.getFundStatus())) {
                return true;
            }
            return false;
        }).collect(Collectors.toList());

        //是结清的话，就把所有资方状态是lending的分期其次找出来
        List<Integer> integerList = Lists.transform(fundLengingList, StagePlan::getStageNo);

        //获取最小的其次信息
        StagePlan minPlan = stagePlanService.getStagePlanByLoanReceiptNo(order.getLoanReceiptNo(), Collections.min(integerList));

        boolean isMarginRepay02 = isMarginRepayCheck(compensateDays, minPlan);

        boolean isMarginRepay = isMarginRepayCheck(compensateDays, plan);


        //当前其次不等于最小其次，不等于最大其次，不是宽限期还款，剩余其次不等于1
        if ((!plan.getStageNo().equals(order.getTotalStage())
                && !plan.getStageNo().equals(minPlan.getStageNo())
                && decideIsCompensateRepay(compensateDays, minPlan)
                && integerList.size() != 1) || isMarginRepay02) {
            Iterator<StagePlan> iterator = fundLengingList.iterator();
            Set<String> planNos = new HashSet<>();
            while (iterator.hasNext()) {
                StagePlan next = iterator.next();
                if (!next.getStagePlanNo().equals(minPlan.getStagePlanNo())) {
                    planNos.add(next.getStagePlanNo());
                } else {
                    iterator.remove();
                }
            }
        }

        StagePlan lastPlan = stagePlanService.getStagePlan(stageOrderNo, order.getTotalStage());
        boolean isLastSettle = lastPlan.getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.name())
                && (DateUtils.compareDate(lastPlan.getHbRepaidTime(), lastPlan.getRepayDate()) < 0 || fundLengingList.size() > 1);

        String payType;
        String serial;
        String intrest = "0.00";
        String totalAmt = "0.00";
        long days = 0;
        //剩余未还本金
        Integer residuePrincipal = 0;
        //是否结清
        boolean isSettle = false;
        //业务日期，格式：yyyyMMdd
        String businessDate = "";

        //判断是否结清
        boolean isSettleUpAt = stageOrderService.isSettleUpAt(compensateDays, plan, order);
        if (DateUtils.compareDate(plan.getRepayDate(), order.getSettleUpAt()) == 0) {
            isSettleUpAt = true;
        }

        /**
         * 提前结清：取按日计息天数
         * 第一期内提前结清，整笔提前结清
         * 第一期内提前结清，多次还款的提前结清
         * 非第一期提前结清，包括剩余分期一次性全部提前结清和分多次提前结清
         */
        if (StagePlanStatusEnum.PAY_OFF.name().equals(order.getHbStatus()) && isLastSettle && !isCompensateRepay && !isMarginRepay && !isSettleUpAt) {
            isSettle = true;
            payType = "PRP";
            serial = DateUtils.dateToString(new Date(), "yyyyMMdd") + stageOrderNo;
            businessDate = DateUtils.dateToString(order.getSettleUpAt(), "yyyyMMdd");

            //资金占用天数，用还款时间减去上一期还款日
            if (plan.getStageNo() > 1) {
                StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, plan.getStageNo() - 1);
                days = DateUtils.betweenDays(order.getSettleUpAt(), stagePlan.getRepayDate());
            } else {
                days = DateUtils.betweenDays(order.getSettleUpAt(), new DateTime(plan.getRepayDate()).minusMonths(1).plusDays(1).toDate()) + 1;
            }
            if (days > 0) {
                for (StagePlan p : fundLengingList) {
                    if (DateUtils.compareDate(p.getRepayDate(), plan.getRepayDate()) >= 0) {
                        residuePrincipal += p.getPrincipal();
                    }
                }
                //结清的还款利息 = 资方利率/360 * 占用天数 * 剩余应还本金   保留两位小数
                intrest = new BigDecimal(configs.getFundInterestRate().get(bank))
                        .divide(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(360), 6, BigDecimal.ROUND_HALF_UP)
                        .multiply(BigDecimal.valueOf(days))
                        .multiply(MoneyUtil.fen2Yuan(residuePrincipal)).setScale(2, BigDecimal.ROUND_HALF_UP).toString();
                totalAmt = new BigDecimal(intrest).add(MoneyUtil.fen2Yuan(plan.getPrincipal())).toString();
            } else {
                intrest = "0.00";
                totalAmt = new BigDecimal(plan.getPrincipal()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP).toString();
            }
        } else {
            if ((StagePlanStatusEnum.LENDING.toString().equals(plan.getHbStatus()) && StagePlanStatusEnum.LENDING.toString().equals(plan.getFundStatus())) || isMarginRepay) {
                businessDate = DateUtils.dateToString(new DateTime(plan.getRepayDate()).plusDays(compensateDays).toDate(), "yyyyMMdd");
            } else {
                int i = DateUtils.compareDate(plan.getHbRepaidTime(), plan.getRepayDate());
                if (i == -1) {
                    businessDate = DateUtils.dateToString(plan.getRepayDate(), "yyyyMMdd");
                } else {
                    businessDate = DateUtils.dateToString(plan.getHbRepaidTime(), "yyyyMMdd");
                }
            }
            payType = "NML";
            serial = DateUtils.dateToString(new Date(), "yyyyMMdd") + plan.getStagePlanNo();
        }

        Date repayStartDt = new DateTime(plan.getRepayDate()).minusMonths(1).plusDays(1).toDate();
        StringBuilder sb = new StringBuilder();
        // 合作机构用户ID
        sb.append(order.getUid()).append("|");
        // 合作机构借据编号
        sb.append(order.getStageOrderNo()).append("|");
        // 业务日期，格式：yyyyMMdd
        sb.append(businessDate).append("|");
        // 还款交易流水号，通过这个编号和还款信息关联
        sb.append(StringUtils.isNotBlank(plan.getTransSerial()) ? plan.getTransSerial() : serial).append("|");
        // 总期数
        sb.append(order.getTotalStage()).append("|");
        // 期次号，从1开始
        sb.append(plan.getStageNo()).append("|");
        // 还款计划开始日期，格式：yyyyMMdd
        sb.append(DateUtils.dateToString(repayStartDt, DateStyle.YYYYMMDD)).append("|");
        // 应还日期，格式：yyyyMMdd
        sb.append(DateUtils.dateToString(plan.getRepayDate(), DateStyle.YYYYMMDD)).append("|");
        // 宽限日期，格式：yyyyMMdd 应还款日+3
        sb.append(DateUtils.dateToString(new DateTime(plan.getRepayDate()).plusDays(compensateDays).toDate(), DateStyle.YYYYMMDD)).append("|");
        // 分期状态，00：分期还款中，01：已结清，03：已删除 固定01
        sb.append("01").append("|");
        // 结清日期，格式：YYYYMMdd
        sb.append(businessDate).append("|");
        // 应还本金（单位元，保留2位小数）
        sb.append(new BigDecimal(plan.getPrincipal()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP)).append("|");
        // 应还利息（单位元，保留2位小数）
        sb.append(isSettle ? intrest : new BigDecimal(plan.getInterest()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP)).append("|");
        // 应还罚息（单位元，保留2位小数）
        sb.append("0.00").append("|");
        // 应还期费用（单位元，保留2位小数）
        sb.append("0.00").append("|");
        // 应还提前还款手续费（单位元，保留2位小数）
        sb.append("0.00").append("|");
        // 应还一次性费用（单位元，保留2位小数）
        sb.append("0.00").append("|");

        // 已还本金（单位元，保留2位小数）
        sb.append(new BigDecimal(plan.getPrincipal()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP)).append("|");
        // 已还利息（单位元，保留2位小数）
        sb.append(isSettle ? intrest : new BigDecimal(plan.getInterest()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP)).append("|");
        // 已还罚息（单位元，保留2位小数）
        sb.append("0.00").append("|");
        // 实还期费用（单位元，保留2位小数）
        sb.append("0.00").append("|");
        // 实还提前还款手续费（单位元，保留2位小数）
        sb.append("0.00").append("|");
        // 实还一次性费用（单位元，保留2位小数）
        sb.append("0.00").append("|");

        //本次实还总金额（单位元，保留2位小数）
        sb.append(isSettle ? totalAmt : new BigDecimal(plan.getTotalAmount()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP)).append("|");
        // 实还本金（单位元，保留2位小数）
        sb.append(new BigDecimal(plan.getPrincipal()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP)).append("|");
        // 实还利息（单位元，保留2位小数）
        sb.append(isSettle ? intrest : new BigDecimal(plan.getInterest()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP)).append("|");
        // 本次实还逾期本金罚息金额（单位元，保留2位小数）
        sb.append("0.00").append("|");
        // 本次实还期费用金额（单位元，保留2位小数）
        sb.append("0.00").append("|");
        // 本次实还提前还款手续费金额（单位元，保留2位小数）
        sb.append("0.00").append("|");
        // 本次实还一次性费用金额（单位元，保留2位小数）
        sb.append("0.00").append("|");
        // 还款计划类型，NML：正常还款计划，PRP：提前还款计划
        sb.append(payType);

        return sb.toString();

    }

    // 还呗状态为PAY_OFF，还呗还款时间 > 逾期天数
    private boolean isMarginRepayCheck(Integer compensateDays, StagePlan stagePlan) {
        Date repayDate = stagePlan.getRepayDate();
        Date date = new DateTime(repayDate).plusDays(compensateDays).withTimeAtStartOfDay().toDate();
        String hbStatus = stagePlan.getHbStatus();
        Date hbRepaidTime = stagePlan.getHbRepaidTime();
        if (StagePlanStatusEnum.PAY_OFF.name().equals(hbStatus) && DateUtils.compareDate(hbRepaidTime, date) > 0) {
            return true;
        }
        return false;
    }

    private boolean decideIsCompensateRepay(Integer compensateDays, StagePlan stagePlan) {
        //优先判断查询出来的还款计划的还款是否是在宽限期内还款
        boolean isCompensateRepay = false;
        Date minRepay = stagePlan.getRepayDate();
        Date minHbRepaidTime = stagePlan.getHbRepaidTime();
        Date date = new DateTime(minRepay).plusDays(compensateDays + 1).withTimeAtStartOfDay().toDate();
        if (DateUtils.compareDate(minRepay, minHbRepaidTime) < 0 && DateUtils.compareDate(date, minHbRepaidTime) > 0) {
            isCompensateRepay = true;
        }
        log.info("{}是否代偿:{}", JSONObject.toJSONString(stagePlan), JSONObject.toJSONString(isCompensateRepay));
        return isCompensateRepay;
    }
}
