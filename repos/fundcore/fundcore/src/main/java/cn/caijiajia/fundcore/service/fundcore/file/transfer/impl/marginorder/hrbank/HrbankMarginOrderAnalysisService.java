package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.marginorder.hrbank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.mapper.RepayPlanMapper;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.IFileAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.margin.AbstractMarginStageInfoFileAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.marginorder.IMarginOrderFileResolveService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 代偿后还款借据变更明细文件
 */
@Slf4j
@Service
@SupportBank(BankEnum.HRBANK)
public class HrbankMarginOrderAnalysisService implements AbstractMarginStageInfoFileAnalysisService, IMarginOrderFileResolveService {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private RepayPlanMapper repayPlanMapper;

    private static final String SYMBOL = "|";

    @Override
    public List<String> getMarginOrders(Date execDt) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andIsMarginEqualTo(true)
                .andHbRepaidTimeBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
                        new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);

        return stagePlans.stream().map(StagePlan::getStageOrderNo)
                .distinct()
                .collect(Collectors.toList());
    }


    @Override
    public String analysis(String bank, String stageOrderNo) {
        // 订单
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        if (stageOrder == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单信息不存在:" + stageOrderNo);
        }

        //repay_plan信息
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria().andStageOrderNoEqualTo(stageOrderNo);
        List<RepayPlan> repayPlans = repayPlanMapper.selectByExample(repayPlanExample);

        StringBuilder sb = new StringBuilder();
        // 借据号
        sb.append(stageOrder.getLoanReceiptNo()).append(SYMBOL);
        //总应还本金
        sb.append(repayPlans.stream().filter(repayPlan -> repayPlan.getDuePrincipal() != null)
                .mapToInt(RepayPlan::getDuePrincipal).sum()).append(SYMBOL);
        //总应还利息
        sb.append(repayPlans.stream().filter(repayPlan -> repayPlan.getDueInterest() != null)
                .mapToInt(RepayPlan::getDueInterest).sum()).append(SYMBOL);
        //总应还罚息
        sb.append(repayPlans.stream().filter(repayPlan -> repayPlan.getDuePenalty() != null)
                .mapToInt(RepayPlan::getDuePenalty).sum()).append(SYMBOL);
        //已还本金
        sb.append(repayPlans.stream().filter(repayPlan -> repayPlan.getActualRepaidPrincipal() != null)
                .mapToInt(RepayPlan::getActualRepaidPrincipal).sum()).append(SYMBOL);
        //已还利息
        sb.append(repayPlans.stream().filter(repayPlan -> repayPlan.getActualRepaidPrincipal() != null)
                .mapToInt(RepayPlan::getActualRepaidInterest).sum()).append(SYMBOL);
        //已还罚息
        sb.append(repayPlans.stream().filter(repayPlan -> repayPlan.getActualRepaidPenalty() != null)
                .mapToInt(RepayPlan::getActualRepaidPenalty).sum()).append(SYMBOL);
        //剩余本金
        sb.append(repayPlans.stream().filter(repayPlan -> repayPlan.getUnpaidPrincipal() != null)
                .mapToInt(RepayPlan::getUnpaidPrincipal).sum()).append(SYMBOL);
        //剩余利息
        sb.append(repayPlans.stream().filter(repayPlan -> repayPlan.getUnpaidInterest() != null)
                .mapToInt(RepayPlan::getUnpaidInterest).sum()).append(SYMBOL);
        //剩余罚息
        sb.append(repayPlans.stream().filter(repayPlan -> repayPlan.getUnpaidPenalty() != null)
                .mapToInt(RepayPlan::getUnpaidPenalty).sum()).append(SYMBOL);
        //当前逾期天数
        sb.append(getMaxOverDay(stageOrderNo));
        return sb.toString();
    }

    /**
     * 获取最近一起代偿的订单分期
     * @param stageOrderNo
     * @return
     */
    private Long getMaxOverDay(String stageOrderNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andIsMarginEqualTo(true)
                .andStageOrderNoEqualTo(stageOrderNo)
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name());
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        StagePlan stagePlan = stagePlans.stream().max(Comparator.comparingInt(StagePlan::getId)).orElse(new StagePlan());

        return Duration.between(stagePlan.getHbRepaidTime().toInstant(), stagePlan.getRepayDate().toInstant()).toDays();
    }
}
