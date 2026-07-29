package cn.caijiajia.feecalculator.service.process.impl.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.BizFlowNodeEnum;
import cn.caijiajia.feecalculator.common.sparkling.constant.SparklingFact;
import cn.caijiajia.feecalculator.domain.bo.context.LoanTrialContext;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.LogUtil;
import cn.caijiajia.feecalculator.service.process.AbstractLendBizFlowService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 还款渠道sparkling返回
 */
@Slf4j
@Component("LendBizFlowP150002")
public class LendBizFlowP150002RepayChannelPostProcess extends AbstractLendBizFlowService {

    @Autowired
    private Configs configs;

    @Override
    public String getName() {
        return BizFlowNodeEnum.lendSparklingRepayChannelPostProcess.name();
    }

    @Override
    public ProcessResult process(ProcessContext<LoanTrialContext> context) {
        JSONObject output = (JSONObject)context.getFacts().get(SparklingFact.OUTPUT_FACT);

        LogUtil.log(log, configs.getLogFlag().getRepayChannelSparkingOut(), "repayChannelSparkingOut", output);

        // THREE_SPLIT_ACCOUNT：三方分账；DOCKING：资金方扣款；PAYMENT：代收转代付；BOTH_SIDE_DEDUCT
        String assetRepayChannel = output.containsKey(SparklingFact.ASSET_REPAY_CHANNEL)?
                output.getString(SparklingFact.ASSET_REPAY_CHANNEL):null;
        context.getRequestParam().getLoanTrialBo().setAssetRepayChannel(assetRepayChannel);
        return createSuccessProcessResult();
    }
}
