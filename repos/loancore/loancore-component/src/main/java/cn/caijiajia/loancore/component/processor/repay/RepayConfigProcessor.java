package cn.caijiajia.loancore.component.processor.repay;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayConfig;
import cn.caijiajia.loancore.component.bo.repay.RepayTermBO;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.processor.repay.context.RepayContext;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import com.google.common.collect.Maps;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.hibernate.annotations.Check;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 加载还款配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/12
 */
@Component
@Setter
public class RepayConfigProcessor extends BaseRepayProcessor<RepayContext> {

    @Autowired
    private ParameterGatewayProxy parameterGatewayProxy;
    @Autowired
    private ConfigsProxy configsProxy;

    @Override
    protected ExecuteStatus doProcess(RepayContext context) {
        final String repaySerialNo = context.getRepayBO().getRepaySerialNo();
        final Map<String, LoanBO> loanMap = context.getLoanMap();
        ExceptionUtils.checkArgument(MapUtils.isNotEmpty(loanMap), String.format("还款流水:%s, 还款订单不能为空", repaySerialNo));
        Map<String, LendConfig> lendConfigMap = Maps.newHashMap();
        Map<String, RepayConfig> repayConfigMap = Maps.newHashMap();
        for (LoanBO loanBO : loanMap.values()) {
            // 加载放款配置
            final LendConfig lendConfig = parameterGatewayProxy.getLendConfig(loanBO);
            lendConfigMap.put(loanBO.getBillNo(), lendConfig);
            // 加载还款配置
            final RepayConfig repayConfig = parameterGatewayProxy.getRepayConfig(loanBO);
            repayConfigMap.put(loanBO.getBillNo(), repayConfig);

        }
        context.setLendConfigMap(lendConfigMap);
        context.setRepayConfigMap(repayConfigMap);
        context.setLoanEventMappingConfigMap(configsProxy.getLoanEventMappingConfigMap());
        //设置还款回灌属性
        RepayUtilService.rechargeConfig(context.getRepayBO(), repayConfigMap);
        return ExecuteStatus.CONTINUE;
    }

}
