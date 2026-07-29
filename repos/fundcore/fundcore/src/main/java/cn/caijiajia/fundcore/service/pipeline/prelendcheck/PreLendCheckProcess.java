package cn.caijiajia.fundcore.service.pipeline.prelendcheck;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.prelendcheck.PreLendCheckService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Slf4j
public class PreLendCheckProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private List<PreLendCheckService> preLendCheckServices;


    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        processContext.addFact(DecisionInputConstant.FACT_PRE_LEND_CHECK_STATUS, StatusEnum.SUCCESS);
        List<PreLendCheckService> services = ServiceSupportUtils.getServices(preLendCheckServices, BankEnum.valueOf(lendTransBo.getLendForm().getBank()));
        if (CollectionUtils.isNotEmpty(services)) {
            services.stream().map(service -> service.check(lendTransBo)).filter(result -> !result.getResult()).findFirst().ifPresent(result -> {
                processContext.addFact(DecisionInputConstant.FACT_PRE_LEND_CHECK_STATUS, StatusEnum.FAIL);
                lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder().status(StatusEnum.FAIL).retMsg(result.getMsg()).build());
                lendTransBo.getLendProcess().setCreditResult(CreditApplyResult.builder().status(StatusEnum.FAIL).retMsg(result.getMsg()).build());
            });
        }

        return next();
    }


}
