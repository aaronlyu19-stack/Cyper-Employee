package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.hrbank;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.AbstractRepayDetailAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve.IRepayDetailResolveService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 华瑞银行代偿后还款分期文件
 */
@Slf4j
@Service
@SupportBank(BankEnum.HRBANK)
public class HrbankRepayDetailAnalysisService extends AbstractRepayDetailAnalysisService implements IRepayDetailResolveService {
    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private StagePlanMapper stagePlanMapper;

    private static final String SYMBOL = "|";

    @Override
    public List<String> getStagePlans(Date execDt) {
        List<StagePlan> stagePlans = getRepayPlan(execDt);
        return stagePlans.stream().map(plan -> plan.getStageOrderNo() + "#" + plan.getStageNo())
                .collect(Collectors.toList());
    }

    /**
     * 获取需要上传给资方的数据
     */
    private List<StagePlan> getRepayPlan(Date execDt) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andIsMarginEqualTo(true)
                .andHbRepaidTimeBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
                        new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanMapper.selectByExample(stagePlanExample);
    }


    @Override
    public String analysis(String bank, String orderPlusStageNo) {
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
        RepayPlanItemBo repayplan = repayPlanService.getRepayPlanByOrderNo(stageOrderNo, stageNo);
        if (stagePlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }
        StringBuilder sb = new StringBuilder();
        // 借据号
        sb.append(stagePlan.getLoanReceiptNo()).append(SYMBOL);
        //期序
        sb.append(stagePlan.getStageNo()).append(SYMBOL);
        //账单日日期
        sb.append(DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYYMMDD)).append(SYMBOL);
        // 应还本金
        sb.append(repayplan.getDuePrincipal()).append(SYMBOL);
        // 应还利息
        sb.append(repayplan.getDueInterest()).append(SYMBOL);
        // 应还罚息
        sb.append(repayplan.getDuePenalty()).append(SYMBOL);
        //应还日期
        sb.append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD)).append(SYMBOL);

        BigDecimal principal = new BigDecimal(repayplan.getActualRepaidPrincipal());
        BigDecimal interest = new BigDecimal(repayplan.getActualRepaidInterest());
        BigDecimal penalty = new BigDecimal(repayplan.getActualRepaidPenalty());
        // 实还本金（单位:元）
        sb.append(principal).append(SYMBOL);
        // 实还利息（单位:元）
        sb.append(interest).append(SYMBOL);
        // 实还罚息
        sb.append(penalty).append(SYMBOL);
        //减免金额
        sb.append("0");

        return sb.toString();
    }
}
