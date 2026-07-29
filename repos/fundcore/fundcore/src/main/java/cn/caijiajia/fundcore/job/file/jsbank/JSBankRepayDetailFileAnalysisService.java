package cn.caijiajia.fundcore.job.file.jsbank;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.RepayDetailLog;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.AbstractRepayDetailAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 江苏银行代偿后还款文件
 */
@Slf4j
@Service
@SupportBank(BankEnum.JSBANK)
public class JSBankRepayDetailFileAnalysisService extends AbstractRepayDetailAnalysisService {


    private static final String SPLIT_SYMBOL = "#";

    private static final String SYMBOL = "|+|";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private RepayPlanService repayPlanService;

    @Autowired
    private StagePlanMapper stagePlanMapper;


    @Override
    public String analysis(String bank, String orderPlusStageNo) {
        String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
        if (orderAndStage.length != 3) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }
        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 还款计划期号
        int stageNo = Integer.parseInt(orderAndStage[1]);
        //ID
        Long repayLogId = (long) Integer.parseInt(orderAndStage[2]);
        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        RepayPlanItemBo repayplan = repayPlanService.getRepayPlanByOrderNo(stageOrderNo, stageNo);
        RepayDetailLog repayDetailLog = repayDetailLogService.getRepayDetailLogById(repayLogId);
        //还款日期
        Date date = repayDetailLog.getCreatedAt();
        if (stagePlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }
        List<String> resultList = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        //借据号
        sb.append(stagePlan.getLoanReceiptNo()).append(SYMBOL);
        //期次
        sb.append(stagePlan.getStageNo()).append(SYMBOL);
        //还款流水号
        sb.append(repayDetailLog.getIncomeSerial()).append(SYMBOL);
        //期次状态
        sb.append("PAY_OFF".equals(stagePlan.getHbStatus()) ? "1" : "2").append(SYMBOL);
        //还款时间
        sb.append(DateUtils.dateToString(date, DateStyle.YYYYMMDDHHMMSS)).append(SYMBOL);
        //应还本金
        sb.append(repayplan.getDuePrincipal()).append(SYMBOL);
        //应还利息
        sb.append(repayplan.getDueInterest()).append(SYMBOL);
        //应还罚息
        sb.append(repayplan.getDuePenalty()).append(SYMBOL);
        //实还本金
        sb.append(repayDetailLog.getPrinciple()).append(SYMBOL);
        //实还利息
        sb.append(repayDetailLog.getInterest()).append(SYMBOL);
        //实还罚息
        sb.append(repayDetailLog.getFee()).append(SYMBOL);
        //实还担保费
//        sb.append(repayDetailLog.getWarrantyFee());
        //由于双担保资金包的场景,这里担保费暂时无法拆分，固定给0
        sb.append(0);

        resultList.add(sb.toString());
        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().contentList(resultList).build();
        return JSONObject.toJSONString(singleAssembleResult);
    }

    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        List<RepayDetailLog> repayDetailLogs = getRepayPlan(executeDate);
        return repayDetailLogs.stream().map(log -> log.getStageOrderNo() + SPLIT_SYMBOL + log.getStageNo() + SPLIT_SYMBOL + log.getId())
                .collect(Collectors.toList());
    }

    private boolean getStagePlan(String stageOrderNo, Integer stageNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andIsMarginEqualTo(true)
                .andStageOrderNoEqualTo(stageOrderNo)
                .andStageNoEqualTo(stageNo)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> stagePlans = stagePlanService.selectByExample(stagePlanExample);
        return CollectionUtils.isNotEmpty(stagePlans);
    }

    private List<RepayDetailLog> getRepayPlan(Date execDt) {
        List<RepayDetailLog> repayDetailLogs = repayDetailLogService.queryRepayDetailByCreatedAt(execDt);
        log.info("江苏银行代偿后文件明细=>{}", repayDetailLogs);
        List<RepayDetailLog> repayDetailLogs1 = repayDetailLogs.
                stream().filter(s -> getStagePlan(s.getStageOrderNo(), s.getStageNo())).collect(Collectors.toList());
        log.info("江苏银行代偿后文件明细v2=>{}", repayDetailLogs1);
        return repayDetailLogs1;
    }


}
