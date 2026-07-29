package cn.caijiajia.fundcore.service.pipeline.credit;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.credit.AccountInfoResp;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.AccountLimitQueryService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.ErrorResponse.CREDIT_NOT_FOUND_MSG;

@Slf4j
public class CreditCheckPassProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private AccountLimitQueryService accountLimitQueryService;

    private static final List<String> CREDIT_FAILED = Lists.newArrayList(CreditStatusEnum.DENIED.toString(), CreditStatusEnum.AUTHORIZED.toString(), CreditStatusEnum.EXPIRED.toString(), CreditStatusEnum.FAILURE.toString());

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(lendTransBo.getCreditInfoCondition());
        return Optional.ofNullable(creditInfo).map(CreditInfoWithBLOBs::getCreditStatus).map(status -> {
            Optional.ofNullable(lendTransBo.getDataJson()).ifPresent(dataJson -> dataJson.put("creditInfo", creditInfo));
            if (CreditStatusEnum.SUCCESS.toString().equals(status)) {
                return availAmountEnough(creditInfo, lendTransBo) ? handleCreditProcess(processContext, lendTransBo, StatusEnum.SUCCESS, null) : handleCreditProcess(processContext, lendTransBo, StatusEnum.FAIL, "可用额度不足");
            } else if (CREDIT_FAILED.contains(status)) {
                return handleCreditProcess(processContext, lendTransBo, StatusEnum.FAIL, creditInfo.getResponseInfo());
            } else {
                return handleCreditProcess(processContext, lendTransBo, StatusEnum.PROCESS, null);
            }
        }).orElseGet(() -> handleCreditProcess(processContext, lendTransBo, StatusEnum.FAIL, CREDIT_NOT_FOUND_MSG));
    }

    public ProcessResult handleCreditProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo, StatusEnum statusEnum, String msg) {
        processContext.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, statusEnum);
        if (StringUtils.isNotBlank(msg) && StatusEnum.FAIL == statusEnum) {
            lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg(msg)
                    .build());
        }
        return createSuccessProcessResult();
    }

    public Boolean availAmountEnough(CreditInfoWithBLOBs creditInfo, LendTransBo lendTransBo) {
        //检查用户的金额，是否在资方的授信额度之内，轻资产可能用户在资方借过，再从还呗借款可能出现额度不足的情况
        AccountInfoResp accountInfo = accountLimitQueryService.getAccountInfo(creditInfo);
        return accountInfo.getAvailAmount() != null && accountInfo.getAvailAmount() >= lendTransBo.getLendForm().getAmount();
    }
}
