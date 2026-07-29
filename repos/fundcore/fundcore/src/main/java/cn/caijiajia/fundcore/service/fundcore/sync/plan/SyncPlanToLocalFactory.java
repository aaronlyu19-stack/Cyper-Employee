package cn.caijiajia.fundcore.service.fundcore.sync.plan;

import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 同步更新还款计划
 */
@Slf4j
@Component
public class SyncPlanToLocalFactory {
    @Autowired
    private DefaultSyncPlanToLocalService defaultSyncPlanToLocalService;
    @Autowired
    private List<ISyncPlanToLocalService> services;

    public void sysStagePlan(List<RepayPlanStoreResult.RepayPlan> plans, RepayTransBo repayTransBo) {
        BankEnum bankEnum = BankEnum.valueOf(repayTransBo.getBank());
        ISyncPlanToLocalService service = ServiceSupportUtils.getAnalysisService(services, bankEnum, defaultSyncPlanToLocalService);
        service.sysStagePlan(plans,repayTransBo);
    }
}
