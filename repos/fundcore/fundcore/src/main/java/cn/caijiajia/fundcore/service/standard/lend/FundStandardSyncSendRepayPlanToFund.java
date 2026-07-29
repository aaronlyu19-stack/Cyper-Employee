package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 上送还款计划给资方（异步）
 */
@Slf4j
@Service
public class FundStandardSyncSendRepayPlanToFund extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private CommonConfigs commonConfigs;

    private static String SYNC_REPAY_PLAN_TO_FUND_BIZ_KEY = "syncRepayPlanToFund";


    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 开启一个新的业务流，异步上送还款计划给资方
        String syncRepayPlanBizKey = Optional.ofNullable(commonConfigs.getSyncBizFlowKeyConfig())
                .map(entry -> entry.get(BizFlowFactsConstants.SYNC_REPAY_PLAN_KEY))
                .orElse(null);
        if (Strings.isNullOrEmpty(syncRepayPlanBizKey)) {
            return createPausedProcessResult("异步还款计划业务流未配置");
        }

        String bizSerial = String.join("_", lendForm.getBizSerial(), lendTransBo.getBizSupport().name(), SYNC_REPAY_PLAN_TO_FUND_BIZ_KEY);
        bizFlowFactory.createBizFlow(syncRepayPlanBizKey, bizSerial, Maps.newHashMap(), lendTransBo);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
