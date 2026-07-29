package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.cebtrust;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.mapper.RepayDetailLogMapper;
import cn.caijiajia.fundcore.service.fundcore.common.LoanIncomeInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.AbstractRepayAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 还款文件
 *
 * @Author wangjingyuan
 * @Date 2019-08-14 17:12
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.CEBTRUST)
public class CebtrustRepayAnalysisService extends AbstractRepayAnalysisService {

    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private RepayDetailLogMapper repayDetailLogMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private LoanIncomeInfoService loanIncomeInfoService;

    @Override
    public String analysis(String bank, String orderPlusStageNo) {
        // 获取还款计划
        Tuple<String, StagePlan> stagePlanTuple = getStagePlan(orderPlusStageNo);
        String stageOrderNo = stagePlanTuple.getLeft();
        StagePlan stagePlan = stagePlanTuple.getRight();
        int stageNo = stagePlan.getStageNo();
        if (stagePlan.getIsMargin() != null && stagePlan.getIsMargin()) {
            log.warn("订单{}第{}期已回购，无需上传", stageOrderNo, stageNo);
            return null;
        }

        // 订单信息
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        // 合约状态，默认NORMAL
        String contractStatus = "NORMAL";
        // 还款类型：PY-正常还款（含逾期还款）FR-提前结清；DC-代偿；WV-减免（根据业务规则，目前不提供支持）；
        String repayType = "PY";
        // RPX-线下还款；RPN-线上代扣
        String repayChannel = "RPN";
        // 计划还款额
        int planAmount = stagePlan.getTotalAmount();
        // 实还金额
        int repayAmount = 0;
        // 计划还款本金
        int principle = stagePlan.getPrincipal();
        // 计划还款利息
        int interest = stagePlan.getInterest();
        // 实还罚息
        int paidReduceAmt = 0;
        // 提前结清偿费
        int settleAmount = 0;
        // 结清标志
        boolean isSettleFlag = false;
        if (StagePlanStatusEnum.PAY_OFF.toString().equals(stageOrder.getHbStatus())) {
            // 订单状态已结清
            contractStatus = "CLEAR";
            // 查询当前结清时段内的所有还款计划
            List<StagePlan> stagePlans = getUnOverdueStagePlans(stageOrderNo, stagePlan.getHbRepaidTime());
            // 当天还多笔且订单已结清，视为提前结清
            if (CollectionUtils.isNotEmpty(stagePlans) &&
                    stagePlanService.settleAdvanceAfterRepayByHb(stagePlans)) {
                // 查询最早一期还款计划(未逾期)
                Integer earlierStageNo = getEarliestStageNo(stagePlans);
                // 未逾期还款计划
                if (earlierStageNo != null && stageNo >= earlierStageNo) {
                    // 当前还款计划为最早的一期
                    // 查询所有提前结清的还款明细，如果已不存在老逻辑，可以不加第一个if..else，并将查询挪到第二个if..else内部
                    RepayDetailLogExample rdlExam = new RepayDetailLogExample();
                    rdlExam.createCriteria().andStageOrderNoEqualTo(stageOrderNo)
                            .andStageNoGreaterThanOrEqualTo(earlierStageNo);
                    List<RepayDetailLog> repayDetailLogs = repayDetailLogMapper.selectByExample(rdlExam);
                    // 为兼容老逻辑而存在的。。。导致效率慢啊啊啊啊啊
                    if (repayDetailLogs == null || repayDetailLogs.size() == 0) {

                    } else {
                        // 禁止执行非结清|逾期还款计划处理逻辑
                        isSettleFlag = true;
                        // 提前结清的利息全部设置为0
                        interest = 0;
                        // 提前结清
                        repayType = "FR";
                        // 所有提前结清的还款计划本金
                        Integer totalPrinciple = stagePlans.stream().map(StagePlan::getPrincipal).reduce(Math::addExact).orElse(0);
                        // 提前结清渠道
                        repayChannel = getRepayChannelAndAmountFromSinglePlan(stagePlan).getLeft();
                        if (earlierStageNo == stagePlan.getStageNo()) {
                            // 提前结清总金额
                            int repayTotalAmt = repayDetailLogs.stream().map(rdl -> rdl.getRepayAmount()).reduce(Math::addExact).get();
                            // 当期还款明细
                            List<RepayDetailLog> repayDetailLog = repayDetailLogs.stream().filter(rdl -> rdl.getStageNo() == earlierStageNo).collect(toList());
                            // 当期实还利息
                            interest = repayDetailLog.stream().map(RepayDetailLog::getInterest).reduce(Math::addExact).get();
                            // 当期结清费用
                            settleAmount += repayTotalAmt - totalPrinciple - interest;
                            planAmount = repayAmount += settleAmount + principle + interest;
                        } else {
                            planAmount = repayAmount = stagePlan.getPrincipal();
                        }
                    }
                }
            }
        }

        // 非结清|逾期还款计划的处理
        if (!isSettleFlag) {
            Tuple<String, Integer> repayChannelAndAmount = getRepayChannelAndAmountFromSinglePlan(stagePlan);
            repayChannel = repayChannelAndAmount.getLeft();
            repayAmount = repayChannelAndAmount.getRight();
            paidReduceAmt = repayAmount - planAmount;
        }
        // 更新还款计划的资方还款状态及订单的资方还款状态（还款计划为最后一期时）
        stagePlanService.updateFundStatusToPayOff(stageOrderNo, stageNo, stagePlan.getHbRepaidTime());
        return new StringBuilder()
                .append(stageOrder.getTransSerial()).append(",")
                .append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD)).append(",")
                .append(stageNo).append(",")
                .append(repayChannel).append(",")
                .append(repayType).append(",")
                .append(Math.max(planAmount, repayAmount)).append(",")
                .append(principle).append(",")
                .append(interest).append(",")
                .append(Math.max(0, paidReduceAmt)).append(",")
                .append(0).append(",")
                .append(settleAmount).append(",")
                .append(0).append(",")
                .append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD)).append(",")
                .append("Y").append(",")
                .append(contractStatus).append(",")
                .append(" ").toString();

    }

    /**
     * 获取最早的非逾期还款期号
     *
     * @param stagePlans
     * @return
     */
    private Integer getEarliestStageNo(List<StagePlan> stagePlans) {
        // 查询非逾期的最早一期还款计划期号
        StagePlan stagePlan = stagePlans.stream()
                // 选择剩余的还款计划
                .min(Comparator.comparing(StagePlan::getRepayDate))
                .orElse(null);
        if (stagePlan == null) {
            return null;
        }
        return stagePlan.getStageNo();
    }

    /**
     * 获取还款渠道和金额
     *
     * @param stagePlan 还款计划
     * @return 还款渠道&还款金额
     */
    private Tuple<String, Integer> getRepayChannelAndAmountFromSinglePlan(StagePlan stagePlan) {
        // 收益记录
        List<LoanIncomeInfoLog> loanIncomeInfoLogList = loanIncomeInfoService.queryIncomeInfoByOrderNoAndStageNo(stagePlan.getStageOrderNo(), stagePlan.getStageNo());
        if (CollectionUtils.isEmpty(loanIncomeInfoLogList)) {
            log.warn("没有入账记录,orderNo:{},stageNo:{}", stagePlan.getStageOrderNo(), stagePlan.getStageNo());
            throw new CjjServerException();
        } else {
            // 统计
            int repayAmount = loanIncomeInfoLogList.stream().map(loanIncomeInfoLog -> loanIncomeInfoLog.getAmount()).reduce(Math::addExact).orElse(0);
            String repayChannel = loanIncomeInfoLogList.stream()
                    .anyMatch(incomeLog ->
                            incomeLog.getBizSeiral().contains("OFFLINE")
                                    || incomeLog.getBizSeiral().contains("PWeChat")
                    ) ? "RPX" : "RPN";
            return new Tuple<>(repayChannel, repayAmount);
        }
    }

    /**
     * 查询还款计划
     *
     * @param orderPlusStageNo 还款订单号和期号的组合
     * @return 订单号&还款计划
     */
    private Tuple<String, StagePlan> getStagePlan(String orderPlusStageNo) {
        String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
        if (orderAndStage.length != 2) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }
        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 还款计划期号
        int stageNo = Integer.parseInt(orderAndStage[1]);
        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }
        return new Tuple<>(stageOrderNo, stagePlan);
    }

    /**
     * 订单已结清的情况下查询当天未逾期的还款计划的总数量
     *
     * @param stageOrderNo   订单号
     * @param hbRepaidTimeDt 还呗还款时间
     * @return 还款计划列表
     */
    private List<StagePlan> getUnOverdueStagePlans(String stageOrderNo, Date hbRepaidTimeDt) {
        List<StagePlan> stagePlans = stagePlanService.getPlansByOrderNoAndHbRepaidTimeBetween(stageOrderNo, new DateTime(hbRepaidTimeDt).withTimeAtStartOfDay().toDate(),
                new DateTime(hbRepaidTimeDt).plusDays(1).withTimeAtStartOfDay().toDate());
        return stagePlans.stream()
                .filter(plan -> {
                    Date hbRepaidTime = new DateTime(plan.getHbRepaidTime()).withTimeAtStartOfDay().toDate();
                    return !hbRepaidTime.after(plan.getRepayDate());
                })
                .collect(toList());
    }
}
