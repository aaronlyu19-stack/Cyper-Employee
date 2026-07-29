package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.snbank;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.RepayDetailLog;
import cn.caijiajia.fundcore.domain.RepayDetailLogWithBLOBs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.AbstractRepayDetailAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.ErrorResponse.REPAY_DETAIL_LOG_ERROR_CODE;
import static cn.caijiajia.fundcore.constant.ErrorResponse.REPAY_DETAIL_LOG_ERROR_MSG;

/**
 * 苏宁银行代偿后还款分期信息解析
 *
 * @author admin
 */
@Slf4j
@Service
@SupportBank(BankEnum.SNBANK)
public class SnbankRepayDetailAnalysisService extends AbstractRepayDetailAnalysisService {
    private static final String SPLIT_SYMBOL = "#";
    private static final int SPLIT_RESULT_LENGTH = 2;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private RepayDetailLogService repayDetailLogService;

    @Autowired
    private RepayPlanService repayPlanService;


    @Override
    public String analysis(String bank, String orderPlusStageNo) {
        String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
        if (orderAndStage.length != SPLIT_RESULT_LENGTH) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, bank + "错误的格式:" + orderPlusStageNo);
        }
        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 还款计划期号
        int stageNo = Integer.parseInt(orderAndStage[1]);
        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "stagePlan还款计划不存在:" + stageOrderNo);
        }
        RepayPlanItemBo repayPlan = repayPlanService.getRepayPlan(stagePlan.getOrderId().longValue(), stageNo);
        if (repayPlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }

        RepayDetailLog repayDetailLog = getRepayDetailLog(stageOrderNo, stageNo);
        StringBuilder sb = new StringBuilder();
        // 1.还款流水号--还款申请业务流水号，平台方代扣的传支付业务流水号即可
        sb.append(repayDetailLog.getIncomeSerial()).append("|");
        // 2.借据号
        sb.append(stagePlan.getLoanReceiptNo()).append("|");
        BigDecimal principal = new BigDecimal(repayDetailLog.getPrinciple()).movePointLeft(2);
        BigDecimal interest = new BigDecimal(repayDetailLog.getInterest()).movePointLeft(2);
        BigDecimal penalty = new BigDecimal(repayDetailLog.getFee()).movePointLeft(2);
        BigDecimal totalAmount = new BigDecimal(repayDetailLog.getRepayAmount()).movePointLeft(2);
        BigDecimal agentCollectionAmt = totalAmount.subtract(principal).subtract(interest).subtract(penalty);
        // 实还融担费为负取0
        if (agentCollectionAmt.compareTo(BigDecimal.ZERO) < 0) {
            agentCollectionAmt = BigDecimal.ZERO;
        }
        // 3.实还总额（单位:元）--客户代偿后还款总金额
        sb.append(totalAmount).append("|");
        // 4.实还本金（单位:元）--客户代偿后总金额中属于利息部分
        sb.append(principal).append("|");
        // 5.实还利息（单位:元）--客户代偿后总金额中属于利息部分
        sb.append(interest).append("|");
        // 6.实还罚息（单位:元）--客户代偿后总金额中属于罚息部分
        sb.append(penalty).append("|");
        // 7.实还融担费（单位:元）--客户代偿后总金额中属于融担费部分
        sb.append(agentCollectionAmt).append("|");
        // 8.还款种类：2-归还欠款
        sb.append("2").append("|");
        // 9.还款成功日期
        sb.append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD)).append("|");
        //10.还款期次
        sb.append(repayDetailLog.getStageNo()).append("|");
        //11.应还总额
        sb.append(new BigDecimal(repayPlan.getDueTotalAmount()).movePointLeft(2)).append("|");
        //12.应还本金
        sb.append(new BigDecimal(repayPlan.getDuePrincipal()).movePointLeft(2)).append("|");
        //13.应还利息
        sb.append(new BigDecimal(repayPlan.getDueInterest()).movePointLeft(2)).append("|");
        //14.应还罚息
        sb.append(new BigDecimal(repayPlan.getDuePenalty()).movePointLeft(2)).append("|");
        //15.应还日期
        sb.append(DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYYMMDD)).append("|");

        //获取减免成分
        List<RepayDetailLogWithBLOBs> repayDetailLogWithBLOBs = repayDetailLogService.queryRepayDetailsWithBLOBS(stageOrderNo, Lists.newArrayList(stageNo));
        if (CollectionUtils.isEmpty(repayDetailLogWithBLOBs)) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "repayDetailLog记录不存在:" + stageOrderNo + ":" + stageNo);
        }
        RepayDetailLogWithBLOBs maxRepayDetailLog = repayDetailLogWithBLOBs.stream()
                .max(Comparator.comparing(RepayDetailLogWithBLOBs::getId)).orElse(new RepayDetailLogWithBLOBs());
        JSONObject rsvData = JSON.parseObject(maxRepayDetailLog.getRsvTxt1());
        //16.减免本金【本金不存在减免】
        sb.append("0").append("|");
        //17.减免利息
        BigDecimal feeFree = Optional.ofNullable(rsvData.getInteger("feeFree")).map(v -> new BigDecimal(v).movePointLeft(2)).orElse(BigDecimal.ZERO);
        sb.append(feeFree).append("|");
        //18.减免罚息
        BigDecimal interestFree = Optional.ofNullable(rsvData.getInteger("interestFree")).map(v -> new BigDecimal(v).movePointLeft(2)).orElse(BigDecimal.ZERO);
        sb.append(interestFree);
        return sb.toString();
    }


    private RepayDetailLog getRepayDetailLog(String stageOrderNo, int stageNo) {
        List<RepayDetailLog> repayDetailLogs = repayDetailLogService.queryRepayDetailLogByOrderNoAndStageNo(stageOrderNo, stageNo);
        RepayDetailLog repayDetailLog = CollectionUtils.isEmpty(repayDetailLogs)
                ? null
                : repayDetailLogs.stream().max(Comparator.comparing(RepayDetailLog::getId))
                .orElse(null);
        if (repayDetailLog == null) {
            throw new CjjServerException(REPAY_DETAIL_LOG_ERROR_CODE,
                    REPAY_DETAIL_LOG_ERROR_MSG + "," + String.format("stageOrderNo:%s,stageNo:%s", stageOrderNo, stageNo));
        }
        return repayDetailLog;
    }
}
