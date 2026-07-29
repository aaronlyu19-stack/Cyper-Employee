package cn.caijiajia.loancore.component.processor.repay;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LogMonitorKeyEnum;
import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.RepayDeductBO;
import cn.caijiajia.loancore.component.bo.repay.RepayIncomeByDeductBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.mapper.RepayMapperProxy;
import cn.caijiajia.loancore.component.monitor.LogMonitorService;
import cn.caijiajia.loancore.component.processor.adapter.repay.RepayIncomeAdapter;
import cn.caijiajia.loancore.component.processor.repay.context.RepayContext;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 还款金额分配及状态更新（出账、代偿等）,此时currentTermMap应为调整后的数据
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/12
 */
@Component
@Slf4j
public class RepayAmountIncomeProcessor extends BaseRepayProcessor<RepayContext> {

    @Autowired
    private RepayIncomeAdapter repayIncomeAdapter;
    @Autowired
    private RepayMapperProxy repayMapperProxy;
    @Autowired
    private RepayUtilService repayUtilService;
    @Autowired
    private LogMonitorService logMonitorService;

    @Override
    protected ExecuteStatus doProcess(RepayContext context) {
        Map<String, List<LoanChangeBO>> resultMap = ObjectUtils.defaultIfNull(context.getRepayIncomeResult(), Maps.newHashMap());
        // 还款订单，按场景分组
        //回灌的订单
        List<RepayLoanBO> rechargeRepayLoan = repayUtilService.rechargeRepayLoan(context.getRepayBO().getRepayLoanList());
        //非回灌的订单
        List<RepayLoanBO> noneRechargeRepayLoan = repayUtilService.noneRechargeRepayLoan(context.getRepayBO().getRepayLoanList());
        Map<RepaySceneEnum, List<RepayLoanBO>> noneRechargeRepayLoanMap = RepayUtilService.orderRepayLoan(noneRechargeRepayLoan);
        // 本次入账
        Map<String, List<TermBO>> innerTermMap = repayMapperProxy.copyTermMap(context.getCurrentTermMap());
        context.getRepayBO().getRepayDeductList().sort(Comparator.comparingInt(RepayDeductBO::getOrder));
        for (RepayDeductBO deductBO : context.getRepayBO().getRepayDeductList()) {
            // 暂存本次原始请求
            Map<String, List<TermBO>> preInnerTermMap = repayMapperProxy.copyTermMap(innerTermMap);
            // 入账处理，更新termBO
            RepayIncomeByDeductBO repayIncomeByDeductBO = repayMapperProxy.buildIncomeByDeduct(deductBO, noneRechargeRepayLoanMap, context.getLoanMap(), innerTermMap, context.getRepayConfigMap());
            repayIncomeByDeductBO.setRepayRechargeLoanBOList(rechargeRepayLoan);
            int leftAmt = repayIncomeAdapter.incomeByDeduct(repayIncomeByDeductBO);
            deductBO.setLeftDeductAmount(leftAmt);

            // 构建本次扣款最终订单变更明细
            List<LoanChangeBO> changeBOS =  repayUtilService.transferChangeBOMap(context.getLoanMap(),preInnerTermMap,
                    innerTermMap, context.getRepayBO(),context.getTermTagMap());
            if (CollectionUtils.isEmpty(changeBOS)) {
                logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_DEDUCT_NOT_INCOME, String.format("扣款单：%s 未入账", deductBO.getDeductBizSerialNo()));
            }
            if (resultMap.containsKey(deductBO.getDeductBizSerialNo())) {
                resultMap.get(deductBO.getDeductBizSerialNo()).addAll(changeBOS);
            } else {
                resultMap.put(deductBO.getDeductBizSerialNo(), changeBOS);
            }
        }
        context.setCurrentTermMap(innerTermMap);

        context.setRepayIncomeResult(resultMap);

        return ExecuteStatus.CONTINUE;
    }

}
