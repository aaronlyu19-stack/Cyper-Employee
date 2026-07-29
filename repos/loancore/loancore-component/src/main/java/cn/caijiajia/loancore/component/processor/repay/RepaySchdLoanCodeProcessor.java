package cn.caijiajia.loancore.component.processor.repay;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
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
 * desc: 还款减免相关账务码生成
 *
 * @author 1+7
 * @date 2024/12/2 4:21 PM
 */
@Component
public class RepaySchdLoanCodeProcessor extends BaseRepayProcessor<RepayIncomeContext> {
    @Autowired
    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;

    @Override
    protected ExecuteStatus doProcess(RepayIncomeContext context) {
        final Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap = ObjectUtils.defaultIfNull(context.getLoanCodeConfigMap(), loanCodeRepositoryProxy.queryLoanCodeConfigMap());
        context.setLoanCodeConfigMap(loanCodeConfigMap);

        List<LoanChangeBO> repaySchdAdjustResultMap = context.getRepayAdjustResult();
        // 生成事件账务码映射配置
        final Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfigMap = context.getLoanEventMappingConfigMap();
        // 生成还款调账相关账务码
        List<LoanCodeDO> repayAdjustLoanCodes = LoanCodeUtils.buildRepayAdjustLoanCode(context, repaySchdAdjustResultMap,
                loanCodeConfigMap, loanEventMappingConfigMap.get(loanEventEnum(context)));
        context.setRepayAdjustLoanCodes(repayAdjustLoanCodes);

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
