package cn.caijiajia.fundcore.service.pipeline.lend.dybank;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CreditConfigs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 东营银行-放款审批
 */

@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_BEFORE_PERSONALIZATION)
public class FundStandardDyBankLendCheckProcess extends AutoNameProcess<LendTransBo> {


    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private CreditConfigs creditConfigs;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        if (!creditConfigs.getDyBankLendCheck()) {
            return createSuccessProcessResult();
        }
        String retMsg = "借款金额%d元大于剩余可用额度%d元，放款失败！";
        Integer lendFormAmount = lendForm.getAmount();
        CreditInfo creditInfo = creditInfoService.querySuccessCreditInfo(CreditInfoCondition.builder()
                .uid(lendForm.getUid()).bank(lendForm.getBank())
                .assetId(lendForm.getAssetId()).build());
        Integer availableLimit = creditInfo == null ? 0 : Optional.ofNullable(creditInfo.getCreditAvailableLimit()).orElse(0);
        if (lendFormAmount > availableLimit) {
            context.addFact(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS, StatusEnum.FAIL);
            context.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.FAIL);
            QuotaHandleResult result = QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg(String.format(retMsg, lendFormAmount, availableLimit))
                    .retCode("2001")
                    .build();
            lendTransBo.getLendProcess().setLendResult(result);
            return createSuccessProcessResult();
        }

        context.addFact(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS, StatusEnum.SUCCESS);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }


}
