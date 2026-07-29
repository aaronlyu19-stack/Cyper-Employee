package cn.caijiajia.fundcore.service.pipeline.lockstage;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feignclient.LoanFeignClient;
import cn.caijiajia.fundcore.bo.fundcorebo.SyncLoanStageBo;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
public class CancelLockStageProcess extends AutoNameProcess<SyncLoanStageBo> {

    @Autowired
    private LoanFeignClient loanFeignClient;

    @Override
    protected ProcessResult doProcess(ProcessContext<SyncLoanStageBo> processContext, SyncLoanStageBo syncLoanStageBo) {
        try {
            loanFeignClient.unlockPlans(syncLoanStageBo.getBizSerial());
        } catch (Exception e) {
            log.warn("bank={}, bizSerial={},stageOrderNo={}, 锁订单同步分期取消", syncLoanStageBo.getBank(), syncLoanStageBo.getBizSerial(), syncLoanStageBo.getStageOrderNo(), e);
        }
        return next();
    }
}
