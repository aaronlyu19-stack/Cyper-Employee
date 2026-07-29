package cn.caijiajia.fundcore.service.pipeline.credit.bobank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_CREDIT_APPLY_STATUS;
import static cn.caijiajia.loanutil.enums.CreditStatusEnum.DENIED;
import static cn.caijiajia.loanutil.enums.CreditStatusEnum.SUCCESS;

/**
 * 授信放款过程连接
 *
 * @author GengZhuozhuo
 * @date 2019-09-16
 */
@Slf4j
@Component
public class BoBankCreditLendConProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {

        if (lendTransBo != null) {
            // 放款阶段阶段
            lendTransBo.setBizSupport(BizSupportEnum.LEND);
        } else {
            lendTransBo = LendTransBo.builder()
                    .bizSupport(BizSupportEnum.LEND)
                    .build();
        }

        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        String bankSupport = lendForm.getBank();
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());

        if (DENIED.name().equals(creditInfo.getCreditStatus())) {
            // 授信失败，直接放款失败
            context.addFact(FACT_CREDIT_APPLY_STATUS, YesNoEnum.NO);

            String reason = "授信失败";
            LendProcessParam lendProcess = lendTransBo.getLendProcess();
            if (lendProcess != null) {
                CreditApplyResult creditResult = lendProcess.getCreditResult();
                if (creditResult != null) {
                    reason = creditResult.getReason();
                }
            }
            buildQuotaFailResult(lendTransBo, reason);
        }

        if (SUCCESS.name().equals(creditInfo.getCreditStatus())) {
            // 授信成功
            context.addFact(FACT_CREDIT_APPLY_STATUS, YesNoEnum.YES);
        }

        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    /**
     * 构建放款失败结果
     *
     * @param lendTransBo
     */
    private void buildQuotaFailResult(LendTransBo lendTransBo, String retMsg) {
        // 授信拒绝，直接放款失败
        QuotaHandleResult lendResult = QuotaHandleResult.builder()
                .status(StatusEnum.FAIL)
                .retMsg(retMsg)
                .build();
        if (lendTransBo.getLendProcess() != null) {
            lendTransBo.getLendProcess().setLendResult(lendResult);
        } else {
            LendProcessParam lendProcessParam = LendProcessParam.builder()
                    .lendResult(lendResult)
                    .build();
            lendTransBo.setLendProcess(lendProcessParam);
        }

    }

}
