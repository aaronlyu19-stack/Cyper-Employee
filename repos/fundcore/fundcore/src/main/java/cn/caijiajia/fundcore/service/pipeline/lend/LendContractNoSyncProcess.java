package cn.caijiajia.fundcore.service.pipeline.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.credit.sync.IContractNoSyncService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Created by huangshimin on 2021-12-24.
 */
@Slf4j
@Component
public class LendContractNoSyncProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private IContractNoSyncService contractNoSyncService;


    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            contractNoSyncService.syncContractNo(lendTransBo.getBank(), lendTransBo.getLendForm().getCreditCardNo(), lendTransBo.getLendForm().getUid(), lendTransBo);
            processContext.addFact(DecisionInputConstant.FACT_CONTRACT_NO_SYNC, StatusEnum.SUCCESS);
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("协议号同步失败", e);
            lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder().status(StatusEnum.FAIL).retMsg("协议号同步失败").build());
            processContext.addFact(DecisionInputConstant.FACT_CONTRACT_NO_SYNC, StatusEnum.FAIL);
            return createSuccessProcessResult();
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
