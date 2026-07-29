package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repayplan.mucfc;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repayplan.AbstractRepayPlanAnalysisService;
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
 * 还款计划解析
 *
 * @Author huxueqiang
 * @Date 2019-08-22 16:38
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.MUCFC)
public class MucfcRepayPlanAnalysisService extends AbstractRepayPlanAnalysisService {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;

    /**
     * 根据订单生成还款计划文件
     *
     * @param bank    资方名称
     * @param orderNo
     * @return
     */
    @Override
    public String analysis(String bank, String orderNo) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        List<StagePlan> plans = stagePlanService.getStagePlanByStageOrderNo(orderNo);
        if (plans == null) {
            throw new CjjClientException(ErrorResponse.REPAY_PLAN_NOT_FOUND_CODE, ErrorResponse.REPAY_PLAN_NOT_FOUND_MSG);
        }
        return plans.stream().map(plan -> {
            Date repayStartDt = new DateTime(plan.getRepayDate()).minusMonths(1).plusDays(1).toDate();
            StringBuilder sb = new StringBuilder();
            // 合作机构用户ID
            sb.append(order.getUid()).append("|");
            // 合作机构借据编号
            sb.append(order.getStageOrderNo()).append("|");
            // 业务日期，格式：yyyyMMdd
            sb.append(DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD)).append("|");
            // 总期数
            sb.append(order.getTotalStage()).append("|");
            // 期次号，从1开始
            sb.append(plan.getStageNo()).append("|");
            // 还款计划开始日期，格式：yyyyMMdd
            sb.append(DateUtils.dateToString(repayStartDt, DateStyle.YYYYMMDD)).append("|");
            // 应还日期，格式：yyyyMMdd
            sb.append(DateUtils.dateToString(plan.getRepayDate(), DateStyle.YYYYMMDD)).append("|");
            // 宽限日期，格式：yyyyMMdd 应还款日+3
            sb.append(DateUtils.dateToString(new DateTime(plan.getRepayDate()).plusDays(3).toDate(), DateStyle.YYYYMMDD)).append("|");
            // 应还本金（单位元，保留2位小数）
            sb.append(new BigDecimal(plan.getPrincipal()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP)).append("|");
            // 应还利息（单位元，保留2位小数）
            sb.append(new BigDecimal(plan.getInterest()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP)).append("|");
            // 应还罚息（单位元，保留2位小数）
            sb.append("0.00").append("|");
            // 应还期费用（单位元，保留2位小数）
            sb.append("0.00").append("|");
            // 应还提前还款手续费（单位元，保留2位小数）
            sb.append("0.00").append("|");
            // 应还一次性费用（单位元，保留2位小数）
            sb.append("0.00").append("|");
            // 实还本金（单位元，保留2位小数）
            sb.append("0.00").append("|");
            // 实还利息（单位元，保留2位小数）
            sb.append("0.00").append("|");
            // 实还罚息（单位元，保留2位小数）
            sb.append("0.00").append("|");
            // 实还期费用（单位元，保留2位小数）
            sb.append("0.00").append("|");
            // 实还提前还款手续费（单位元，保留2位小数）
            sb.append("0.00").append("|");
            // 实还一次性费用（单位元，保留2位小数）
            sb.append("0.00").append("|");
            // 还款计划类型，NML：正常还款计划，PRP：提前还款计划
            sb.append("NML");

            return sb.toString();
        }).collect(Collectors.joining(CommonConstant.LINE_SEPERATOR));
    }
}
