package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.dybank;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.RepayPlanExample;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.AbstractRepayDetailAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve.IRepayDetailResolveService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 东营银行代偿后还款分期信息解析
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.DYBANK,supportBanks = {BankEnum.DYXWDBANK})
public class DyBankRepayDetailAnalysisService extends AbstractRepayDetailAnalysisService implements IRepayDetailResolveService {

    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private RepayDetailLogService repayDetailLogService;


    private static final String SYMBOL = "|";

    @Override
    public List<String> getStagePlans(Date execDt) {
        List<RepayPlanItemBo> stagePlans = getRepayPlan(execDt);
        if (CollectionUtils.isEmpty(stagePlans)) {
            return Lists.newArrayList();
        }
        return stagePlans.stream().map(plan -> plan.getStageOrderNo() + "#" + plan.getStageNo())
                .collect(Collectors.toList());
    }


    /**
     * 获取需要上传给资方的数据
     */
    private List<RepayPlanItemBo> getRepayPlan(Date execDate) {
        LocalDate localDate = LocalDateUtils.dateToLocalDate(execDate);

        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria().andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                .andHbStatusEqualTo(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode())
                .andHbRepaidTimeBetween(LocalDateUtils.localDate2Date(localDate),LocalDateUtils.localDateToDate(localDate.plusDays(1)) )
                .andFundStatusEqualTo(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode())
                .andActualLabelEqualTo(ClearingRepayLabelEnum.COMPENSATORY.getCode());

        return repayPlanService.listBlobByExample(repayPlanExample);
    }


    @Override
    public String analysis(String bank, String orderPlusStageNo) {

        try {
            String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
            if (orderAndStage.length != 2) {
                throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
            }
            // 订单号
            String stageOrderNo = orderAndStage[0];
            // 还款计划期号
            int stageNo = Integer.parseInt(orderAndStage[1]);

            //订单信息
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);

            //repay_plan
            RepayPlanItemBo repayplan = repayPlanService.getRepayPlan(order.getId().longValue(), stageNo);

            StringBuilder sb = new StringBuilder();
            // 业务日期
            sb.append(DateUtils.dateToString(repayplan.getHbRepaidTime(), DateStyle.YYYY_MM_DD)).append(SYMBOL);
            // 合同号
            sb.append(order.getLoanReceiptNo()).append(SYMBOL);
            // 贷款编号
            sb.append(order.getLoanReceiptNo()).append(SYMBOL);
            // 还款日期
            sb.append(DateUtils.dateToString(repayplan.getHbRepaidTime(), DateStyle.YYYY_MM_DD)).append(SYMBOL);
            // 还款流水号
            sb.append(repayplan.getStagePlanNo()).append(SYMBOL);
            // 本期应还本金
            sb.append(fen2Yuan(repayplan.getDuePrincipal())).append(SYMBOL);
            // 本期实还本金
            sb.append(fen2Yuan(repayplan.getActualRepaidPrincipal())).append(SYMBOL);
            // 本期应还利息
            sb.append(fen2Yuan(repayplan.getDueInterest())).append(SYMBOL);
            // 本期实还利息
            sb.append(fen2Yuan(repayplan.getActualRepaidInterest())).append(SYMBOL);
            // 本期应还罚息金额
            sb.append(fen2Yuan(repayplan.getDuePenalty())).append(SYMBOL);
            // 本期实还罚息金额
            sb.append(fen2Yuan(repayplan.getActualRepaidPenalty())).append(SYMBOL);
            // 本期应还复利金额
            sb.append(BigDecimal.ZERO.toPlainString()).append(SYMBOL);
            // 本期实还复利金额
            sb.append(BigDecimal.ZERO.toPlainString()).append(SYMBOL);
            // 还款期数
            sb.append(repayplan.getStageNo().toString()).append(SYMBOL);
            // 还款类型
            sb.append("2").append(SYMBOL);
            // 还款动作
            sb.append("").append(SYMBOL);
            // 还款银行卡号
            sb.append("");

            return sb.toString();
        } catch (Exception e) {
            return null;
        }
    }


    private String fen2Yuan(Integer amt) {
        if (amt == null) {
            return BigDecimal.ZERO.toPlainString();
        }
        return MoneyUtil.fen2Yuan(amt).toPlainString();
    }

}
