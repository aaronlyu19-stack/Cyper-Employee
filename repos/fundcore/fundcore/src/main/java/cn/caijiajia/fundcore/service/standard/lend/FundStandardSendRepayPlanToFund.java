package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.lend.synPlan.SynPlanToFundService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Created by huangshimin on 2022-08-19.
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_SYNC_REPAY_PLAN)
public class FundStandardSendRepayPlanToFund extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private SynPlanToFundService synPlanToFundService;

    @Autowired
    private CommonConfigs commonConfigs;

    @Autowired
    private StageOrderService stageOrderService;



    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 开启一个新的业务流，异步上送还款计划给资方
        String syncRepayPlanBizKey = Optional.ofNullable(commonConfigs.getSyncBizFlowKeyConfig())
                .map(entry -> entry.get(lendForm.getBank()))
                .orElse(null);
        try {
            if (!Strings.isNullOrEmpty(syncRepayPlanBizKey)) {
                StageOrder order = stageOrderService.getStageOrderByStageOrderNo(lendForm.getStageOrderNo());
                synPlanToFundService.synPlanToFund(order, null, syncRepayPlanBizKey);
            }
        } catch (Exception e) {
            return createPausedProcessResult("重新推送还款计划");
        }

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
