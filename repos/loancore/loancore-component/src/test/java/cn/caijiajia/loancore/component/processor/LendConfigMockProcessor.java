package cn.caijiajia.loancore.component.processor;

import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.processor.lend.BaseLendProcessor;
import cn.caijiajia.loancore.component.processor.lend.context.LendContext;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * <pre>
 * 加载放款配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class LendConfigMockProcessor extends BaseLendProcessor<LendContext> {

    @Override
    public ExecuteStatus doProcess(LendContext context) {
        // 放款配置
        LendConfig lendConfig = new LendConfig();
        lendConfig.setCycleType(CycleType.M);
        lendConfig.setCycleIntervalValue(1);
        lendConfig.setStmt(Indicator.N);
        lendConfig.setDefaultCalcInterestType(CalcInterestType.BY_TERM);
        lendConfig.setGuarantee(Indicator.Y);
        lendConfig.setGuaranteeFeeTangent(new BigDecimal("0.0899"));
        lendConfig.setGuaranteeFeeCalcMethod(GuaranteeFeeCalcMethod.DIFF);
        lendConfig.setDoubleGuarantee(Indicator.N);
        context.setLendConfig(lendConfig);
        return ExecuteStatus.CONTINUE;
    }

    @Override
    protected boolean snapshot() {
        return false;
    }
}
