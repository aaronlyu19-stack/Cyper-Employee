package cn.caijiajia.loancore.component.processor.lend.fund;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.processor.lend.BaseLendProcessor;
import cn.caijiajia.loancore.component.processor.lend.context.LendContext;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <pre>
 * 加载放款配置
 * LendConfig 为通用借款场景配置
 * 小贷标准实现
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class FundLendConfigProcessor extends BaseLendProcessor<LendContext> {

    @Autowired
    @Setter
    private ParameterGatewayProxy parameterGatewayProxy;
    @Autowired
    @Setter
    protected ConfigsProxy configs;

    @Override
    public ExecuteStatus doProcess(LendContext context) {
        final LoanBO loanBO = ObjectUtil.getWithoutNull(context.getLoan(), "借款请求对象不能为空");
        // 获取借款配置 TODO修改成资金配置
        final LendConfig lendConfig = parameterGatewayProxy.getLendConfig(loanBO);
        if (Indicator.isTrue(loanBO.getJointLoan())) {
            ExceptionUtils.checkArgument(lendConfig.getJointLoanConfig() != null
                    && lendConfig.getJointLoanConfig().isJointLoan(), ErrorResponseEnum.LEND_JOINT_LOAN_CONFIG_ERROR);
        } else {
            ExceptionUtils.checkArgument(lendConfig.getJointLoanConfig() == null
                    || !lendConfig.getJointLoanConfig().isJointLoan(), ErrorResponseEnum.LEND_JOINT_LOAN_CONFIG_ERROR);
        }
        context.setLendConfig(lendConfig);
        context.setLoanEventMappingConfigMap(configs.getFundLoanEventMappingConfigMap());
        return ExecuteStatus.CONTINUE;
    }

    @Override
    protected boolean snapshot() {
        return false;
    }

}
