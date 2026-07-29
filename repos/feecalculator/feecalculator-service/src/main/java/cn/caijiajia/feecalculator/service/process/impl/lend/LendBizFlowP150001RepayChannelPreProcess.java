package cn.caijiajia.feecalculator.service.process.impl.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.BizFlowNodeEnum;
import cn.caijiajia.feecalculator.common.sparkling.constant.SparklingFact;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.domain.bo.context.LoanTrialContext;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.LogUtil;
import cn.caijiajia.feecalculator.service.process.AbstractLendBizFlowService;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 还款渠道sparkling参数预处理
 */
@Slf4j
@Component("LendBizFlowP150001")
public class LendBizFlowP150001RepayChannelPreProcess extends AbstractLendBizFlowService {

    @Autowired
    private Configs configs;

    @Override
    public String getName() {
        return BizFlowNodeEnum.lendSparklingRepayChannelPreProcess.name();
    }

    @Override
    public ProcessResult process(ProcessContext<LoanTrialContext> context) {
        LoanTrialBo loanTrialBo = context.getRequestParam().getLoanTrialBo();

        Map<String,Object> repayChannelMap = Maps.newHashMap();
        repayChannelMap.put(SparklingFact.ASSET_BANK,loanTrialBo.getBank());
        repayChannelMap.put(SparklingFact.ASSET_ID,loanTrialBo.getAssetId());
        repayChannelMap.put(SparklingFact.REQUEST_SOURCE,SparklingFact.SYSTEM_NAME);

        LogUtil.log(log, configs.getLogFlag().getRepayChannelSparkingIn(), "repayChannelSparkingIn",
                LogUtil.buildSparkingIn(SparklingFact.LEND_FACT, repayChannelMap));

        context.addFacts(repayChannelMap);

        return createSuccessProcessResult();
    }
}
