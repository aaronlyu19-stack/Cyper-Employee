package cn.caijiajia.loancore.component.processor.repay.v2.income;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.LoanTypeEnum;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.processor.repay.BaseRepayProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContext;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContextV2;
import cn.caijiajia.loancore.component.util.LoanCodeUtils;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * desc: 还款相关账务码生成
 *
 * @author 1+7
 * @date 2024/12/2 4:21 PM
 */
@Component
public class JointLoanRepayLoanCodeGenerateProcessor extends BaseRepayProcessor<RepayIncomeContextV2> {
    @Autowired
    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;

    @Override
    protected ExecuteStatus doProcess(RepayIncomeContextV2 context) {
        final Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap = ObjectUtils.defaultIfNull(context.getLoanCodeConfigMap(), loanCodeRepositoryProxy.queryLoanCodeConfigMap());
        // 生成事件账务码映射配置
        final Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfigMap = context.getLoanEventMappingConfigMap();
        LoanEventMappingConfig loanEventMappingConfig = loanEventMappingConfigMap.get(loanEventEnum(context));
        // 生成调账、还款相关账务码
        List<LoanCodeDO> repayAdjustLoanCodes = LoanCodeUtils.buildRepayAdjustLoanCode(context, context.getRepayAdjustResult(), loanCodeConfigMap, loanEventMappingConfig);

        repayAdjustLoanCodes.forEach(loanCodeDO -> loanCodeDO.setLoanType(LoanTypeEnum.JOINT_LOAN_MAIN.name()));
        Map<String, List<LoanCodeDO>> repayLoanCodes = LoanCodeUtils.buildRepayLoanCode(context, context.getRepayIncomeResult(), loanCodeConfigMap, loanEventMappingConfig);
        repayLoanCodes.values().stream().flatMap(List::stream).forEach(loanCodeDO -> loanCodeDO.setLoanType(LoanTypeEnum.JOINT_LOAN_MAIN.name()));

        context.setRepayAdjustLoanCodes(repayAdjustLoanCodes);
        context.setRepayLoanCodeByDeduct(repayLoanCodes);
        context.setLoanCodeConfigMap(loanCodeConfigMap);

        return ExecuteStatus.CONTINUE;
    }

    protected LoanEventEnum loanEventEnum(RepayIncomeContext context){
        RepayBO repayBO = context.getRepayBO();
        if (repayBO.getLoanEventEnum() != null) {
            return repayBO.getLoanEventEnum();
        }
        LoanEventEnum loanEventEnum = LoanEventEnum.REPAY;
        repayBO.setLoanEventEnum(loanEventEnum);
        return loanEventEnum;
    }
}
