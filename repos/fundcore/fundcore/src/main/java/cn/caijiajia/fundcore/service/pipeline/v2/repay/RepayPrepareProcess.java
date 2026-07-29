package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.pipeline.v2.repay.repaycheck.AbstractRepayPrepareService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Created by huangshimin on 2019-08-04.
 */
@Slf4j
@Component
public class RepayPrepareProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private List<AbstractRepayPrepareService> abstractRepayPrepareServices;

    /**
     * 根据资方选择对应的还款前置检查
     *
     * @param processContext
     * @param repayTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        AbstractRepayPrepareService repayPrepareService = findSupportService(repayTransBo.getBank());
        return repayPrepareService.repayCheck(processContext, repayTransBo);
    }

    public AbstractRepayPrepareService findSupportService(String bank) {
        try {
            BankEnum bankEnum = BankEnum.valueOf(bank);
            return ServiceSupportUtils.getAnalysisService(abstractRepayPrepareServices, bankEnum);
        }catch (Exception e){
            log.warn("未实现相关的资方类");
        }
        return null;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
