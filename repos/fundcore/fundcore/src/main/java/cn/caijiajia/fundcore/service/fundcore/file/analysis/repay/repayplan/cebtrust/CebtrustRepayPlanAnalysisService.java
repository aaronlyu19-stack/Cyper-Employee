package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repayplan.cebtrust;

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

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款计划解析
 *
 * @Author wangjingyuan
 * @Date 2019-06-14 10:24
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.CEBTRUST)
public class CebtrustRepayPlanAnalysisService extends AbstractRepayPlanAnalysisService {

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
            // 渠道方平台贷款合同号
            sb.append(order.getTransSerial()).append(",");
            // 总期次号
            sb.append(order.getTotalStage()).append(",");
            // 当前期次
            sb.append(plan.getStageNo()).append(",");
            // 分期开始日期
            sb.append(DateUtils.dateToString(repayStartDt, DateStyle.YYYYMMDD)).append(",");
            // 分期结束日期
            sb.append(DateUtils.dateToString(plan.getRepayDate(), DateStyle.YYYYMMDD)).append(",");
            // 结清日期
            sb.append("").append(",");
            // 应还本金
            sb.append(plan.getPrincipal()).append(",");
            // 应还利息
            sb.append(plan.getInterest()).append(",");
            // 实还本金
            sb.append("").append(",");
            // 实还利息
            sb.append("").append(",");
            // 剩余本金
            sb.append("").append(",");
            // 剩余利息
            sb.append("").append(",");
            // 还款状态
            sb.append("NORMAL");
            return sb.toString();
        }).collect(Collectors.joining(CommonConstant.LINE_SEPERATOR));
    }
}
