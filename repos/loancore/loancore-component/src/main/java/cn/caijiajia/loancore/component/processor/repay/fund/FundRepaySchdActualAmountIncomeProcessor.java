package cn.caijiajia.loancore.component.processor.repay.fund;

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
import cn.caijiajia.loancore.component.processor.repay.BaseRepayProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.RepayContext;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 资金账应结金额入账
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/12
 */
@Component
public class FundRepaySchdActualAmountIncomeProcessor extends BaseRepayProcessor<RepayContext> {
    @Autowired
    private RepayMapperProxy repayMapperProxy;
    @Autowired
    private RepayUtilService repayUtilService;
    @Autowired
    private RepayIncomeAdapter repayIncomeAdapter;
    @Autowired
    private LogMonitorService logMonitorService;

    @Override
    protected ExecuteStatus doProcess(RepayContext context) {
        // 入账最终结果
        Map<String, List<LoanChangeBO>> resultMap = Maps.newHashMap();
        //回灌的订单
        List<RepayLoanBO> rechargeRepayLoan = repayUtilService.rechargeRepayLoan(context.getRepayBO().getRepayLoanList());
        //非回灌的订单
        List<RepayLoanBO> noneRechargeRepayLoan = repayUtilService.noneRechargeRepayLoan(context.getRepayBO().getRepayLoanList());
        Map<RepaySceneEnum, List<RepayLoanBO>> noneRechargeRepayLoanMap = repayUtilService.orderRepayLoan(noneRechargeRepayLoan);
        // 复制中间变化-当前分期计划列表
        Map<String, List<TermBO>> innerTermMap = repayMapperProxy.copyTermMap(context.getCurrentTermMap());

        // 按顺序入账
        final List<RepayDeductBO> repayDeductList = context.getRepayBO().getRepayDeductList();
        repayDeductList.sort(Comparator.comparingInt(RepayDeductBO::getOrder));
        for (RepayDeductBO deductBO : repayDeductList) {
            // 保存分期计划前值
            Map<String, List<TermBO>> preInnerTermMap = repayMapperProxy.copyTermMap(innerTermMap);
            // 应结入账
            RepayIncomeByDeductBO repayIncomeByDeductBO = repayMapperProxy.buildIncomeByDeduct(deductBO, noneRechargeRepayLoanMap, context.getLoanMap(), innerTermMap, context.getRepayConfigMap());
            repayIncomeByDeductBO.setRepayRechargeLoanBOList(rechargeRepayLoan);
            repayIncomeAdapter.schdActualIncome(repayIncomeByDeductBO);
            // 计算分期计划变化值: 后置 - 前值
            List<LoanChangeBO> changeBOList = repayUtilService.transferChangeBOMap(context.getLoanMap(), preInnerTermMap, innerTermMap,
                    context.getRepayBO(),context.getTermTagMap());
            if (CollectionUtils.isEmpty(changeBOList)) {
                logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_DEDUCT_NOT_INCOME, String.format("应结-扣款单：%s 未入账", deductBO.getDeductBizSerialNo()));
            }
            resultMap.put(deductBO.getDeductBizSerialNo(), changeBOList);
        }

        context.setCurrentTermMap(innerTermMap);
        context.setRepayIncomeResult(resultMap);
        return ExecuteStatus.CONTINUE;
    }

}
