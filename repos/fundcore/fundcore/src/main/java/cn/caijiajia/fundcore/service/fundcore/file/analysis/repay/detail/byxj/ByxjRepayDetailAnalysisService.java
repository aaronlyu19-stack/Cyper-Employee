package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.byxj;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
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
 * 北银消金还款明细文件
 * created by yuboyang on 2022/9/23
 */
@Slf4j
@Service
@SupportBank(BankEnum.BYXJ)
public class ByxjRepayDetailAnalysisService extends AbstractRepayDetailAnalysisService implements IRepayDetailResolveService {
    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private StageOrderService stageOrderService;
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
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        if (stagePlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }
        StringBuilder sb = new StringBuilder();
        //渠道id
        sb.append("003501").append(SYMBOL);
        //订单号
        sb.append(stageOrder.getTransSerial()).append(SYMBOL);
        //资产号
        sb.append("HUANBEI").append(SYMBOL);
        // 申请编号（北银借据号）
        sb.append(stagePlan.getLoanReceiptNo()).append(SYMBOL);
        //身份证号
        sb.append("").append(SYMBOL);
        //姓名
        sb.append("").append(SYMBOL);
        //账单期数
        sb.append(repayplan.getStageNo()).append(SYMBOL);
        //应还款日
        sb.append(DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYY_MM_DD)).append(SYMBOL);
        //实际还款日
        sb.append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYY_MM_DD)).append(SYMBOL);
        //当前逾期天数
        sb.append((DateUtils.getIntervalDays(stagePlan.getHbRepaidTime(), stagePlan.getRepayDate()))).append(SYMBOL);
        BigDecimal interest = new BigDecimal(stagePlan.getInterest());
        BigDecimal principal = new BigDecimal(stagePlan.getPrincipal());
        BigDecimal Total = new BigDecimal(stagePlan.getTotalAmount());
        // 应还本金
        sb.append(principal.movePointLeft(2)).append(SYMBOL);
        //已还本金
        sb.append(principal.movePointLeft(2)).append(SYMBOL);
        //应还款总金额
        sb.append(Total.movePointLeft(2)).append(SYMBOL);
        //已还款总金额
        sb.append(Total.movePointLeft(2)).append(SYMBOL);
        //应还利息
        sb.append(interest.movePointLeft(2)).append(SYMBOL);
        //逾期利息
        sb.append("0").append(SYMBOL);
        // 实还利息（单位:元）
        sb.append(interest.movePointLeft(2)).append(SYMBOL);
        //代偿标志
        sb.append("Y").append(SYMBOL);
        //结清标志
        sb.append("Y").append(SYMBOL);
        //数据日期
        sb.append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYY_MM_DD)).append(SYMBOL);//数据日期即为实际还款日期
        /*Date date = new Date();
        sb.append(DateUtils.dateToString(date, DateStyle.YYYY_MM_DD)).append(SYMBOL);*/
        return sb.toString();
    }
}
