package cn.caijiajia.loancore.component.processor.repay;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContext;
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
 * desc:
 *
 * @author 1+7
 * @date 2024/10/11 6:43 PM
 */
@Component
public class RepayLoanCodeGenerateProcessor extends BaseRepayProcessor<RepayIncomeContext> {
    @Autowired
    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;

    @Override
    protected ExecuteStatus doProcess(RepayIncomeContext context) {
        // 账务码配置
        final Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap = ObjectUtils.defaultIfNull(context.getLoanCodeConfigMap(), loanCodeRepositoryProxy.queryLoanCodeConfigMap());
        // 事件账务码映射配置
        final Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfigMap = context.getLoanEventMappingConfigMap();
        LoanEventMappingConfig loanEventMappingConfig = loanEventMappingConfigMap.get(loanEventEnum(context));
        // 变动明细
        Map<String, List<LoanChangeBO>> repayIncomeResultMap = context.getRepayIncomeResult();
        // 生成还款相关账务码
        Map<String, List<LoanCodeDO>> repayLoanCodeByDeduct = LoanCodeUtils.buildRepayLoanCode(context, repayIncomeResultMap,
                loanCodeConfigMap, loanEventMappingConfig);
        context.setRepayLoanCodeByDeduct(repayLoanCodeByDeduct);
        context.setLoanCodeConfigMap(loanCodeConfigMap);
        return ExecuteStatus.CONTINUE;
    }

    protected LoanEventEnum loanEventEnum(RepayIncomeContext context){
        if (context.getRepayBO().getLoanEventEnum() != null) {
            return context.getRepayBO().getLoanEventEnum();
        }
        LoanEventEnum loanEventEnum = LoanEventEnum.REPAY;
        context.getRepayBO().setLoanEventEnum(loanEventEnum);
        return loanEventEnum;
    }
}
