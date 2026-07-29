package cn.caijiajia.loancore.component.processor.logincome.lend;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 数禾账务回灌放款配置Processor
 *
 * @author wangzhicheng
 **/
@Component
public class LoanLogLendConfigProcessor extends BaseCommonProcessor<LogIncomeContext> {

    @Autowired
    @Setter
    protected ConfigsProxy configs;

    @Autowired
    @Setter
    private ParameterGatewayProxy parameterGatewayProxy;

    @Autowired
    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;

    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        // 放款配置
        final LendConfig lendConfig = parameterGatewayProxy.getLendConfig(context.getLoanBO());
        context.setLendConfig(lendConfig);
        // 账务码事件映射配置
        context.setLoanEventMappingConfigMap(configs.getLoanEventMappingConfigMap());
        // 账务码配置
        Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap = loanCodeRepositoryProxy.queryLoanCodeConfigMap();
        context.setLoanCodeConfigMap(loanCodeConfigMap);
        return ExecuteStatus.CONTINUE;
    }
}
