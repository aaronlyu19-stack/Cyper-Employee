package cn.caijiajia.loancore.component.processor.account;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.bo.account.AccountBO;
import cn.caijiajia.loancore.component.bo.account.AccountConfig;
import cn.caijiajia.loancore.component.processor.account.context.AccountContext;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <pre>
 * 加载信贷账户配置
 * AccountConfig 为通用信贷账户场景配置
 * 小贷标准实现
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class AccountConfigProcessor extends BaseCommonProcessor<AccountContext> {

    @Autowired
    @Setter
    private ParameterGatewayProxy parameterGatewayProxy;

    @Override
    public ExecuteStatus doProcess(AccountContext context) {
        final AccountBO accountBO = ObjectUtil.getWithoutNull(context.getAccount(), "信贷账户业务对象不能为空");
        // 获取借款配置
        final AccountConfig accountConfig = parameterGatewayProxy.getAccountConfig(accountBO);
        context.setAccountConfig(accountConfig);
        return ExecuteStatus.CONTINUE;
    }

    @Override
    protected boolean snapshot() {
        return false;
    }

}
