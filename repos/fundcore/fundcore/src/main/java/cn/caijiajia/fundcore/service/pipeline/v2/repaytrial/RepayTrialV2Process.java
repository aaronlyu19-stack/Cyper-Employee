package cn.caijiajia.fundcore.service.pipeline.v2.repaytrial;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayTrial.FundConfigRepayTrialCheckService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.impl.CommonRepayService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Created by hubiao on 2019/11/15.
 */
@Slf4j
@Component
public class RepayTrialV2Process extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private CommonRepayTrialService commonRepayTrialService;
    @Autowired
    private CommonRepayService commonRepayService;
    @Autowired
    private FundConfigRepayTrialCheckService fundConfigRepayTrialCheckService;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    /**
     * 还款试算
     *
     * @param processContext
     * @param repayTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            String bank = repayTransBo.getBank();
            commonRepayService.prepareRepayParam(repayTransBo);
            RepayTrialResp repayTrialResp = commonRepayTrialService.repayTrialV2(repayTransBo);
            repayTransBo.setRepayTrialResp(repayTrialResp);

            // 只有扣款，并且在灰度内才走校验
            if (Objects.equals(repayTransBo.getTransType(), TransType.REPAY.name())
                    && (repayTransBo.isRepayCheckGrayFlag() || standardGrayChecker.support(StandardBusinessTypeEnum.REPAY_CHECK.name(), repayTransBo.getBank(), repayTransBo.getUid(), repayTransBo.getAssetId()))) {
                // 试算后，走试算校验的处理类
                fundConfigRepayTrialCheckService.repayTrialCheck(repayTransBo);
            }


            if (repayTrialResp != null && StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())) {
                repayTransBo.setRepayTrialResp(repayTrialResp);
                repayTransBo.setAmount(BankEnum.YILLION.name().equals(bank) ? MoneyUtil.yuan2Fen(repayTrialResp.getTrialAmount())
                        : repayTrialResp.getTrialAmount().intValue());
                return createSuccessProcessResult();
            }
            return createPausedProcessResult("试算失败，重新试算");
        } catch (CjjClientException e) {
            buildRepayTrialResult(processContext, repayTransBo, e.getMessage());
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("还款试算异常", e);
            return createPausedProcessResult("还款试算异常");
        }
    }

    private void buildRepayTrialResult(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo, String retMsg) {
        RepayResult result = RepayResult.builder().status(StatusEnum.FAIL)
                .retMsg(retMsg)
                .build();
        repayTransBo.setRepayResult(result);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
