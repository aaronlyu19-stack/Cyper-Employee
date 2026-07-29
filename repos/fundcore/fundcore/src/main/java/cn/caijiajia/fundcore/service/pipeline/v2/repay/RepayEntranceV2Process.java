package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.service.fundcore.repay.repayentrance.DefaultRepayEntranceHandle;
import cn.caijiajia.fundcore.service.fundcore.repay.repayentrance.RepayEntranceHandle;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 还款入口process
 *
 * @Author wangjingyuan
 * @Date 2019-06-05 10:23
 * @Version 1.0
 **/
@Slf4j
@Service
public class RepayEntranceV2Process extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private List<RepayEntranceHandle> repayEntranceHandles;
    @Autowired
    private DefaultRepayEntranceHandle defaultRepayEntranceHandle;

    /**
     * 还款入口
     *
     * @param processContext
     * @param repayTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        return ServiceSupportUtils.getAnalysisService(repayEntranceHandles, BankEnum.valueOf(repayTransBo.getBank()), defaultRepayEntranceHandle).handle(processContext, repayTransBo);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
