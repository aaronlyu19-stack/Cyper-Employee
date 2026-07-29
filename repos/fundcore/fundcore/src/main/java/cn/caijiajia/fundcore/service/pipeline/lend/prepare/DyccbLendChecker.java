package cn.caijiajia.fundcore.service.pipeline.lend.prepare;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CreditConfigs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.CheckStatus;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

@Slf4j
@Component
public class DyccbLendChecker implements ILendChecker {

    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private CreditConfigs creditConfigs;

    @Override
    public CheckStatus check(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        if (creditInfo == null || !CreditStatusEnum.SUCCESS.name().equals(creditInfo.getCreditStatus())) {
            return CheckStatus.PASS;
        }
        if (StringUtils.isEmpty(creditConfigs.getDyccbCreditAbleStartDate())) {
            return CheckStatus.PASS;
        }
        Date ableStartDate = DateUtils.stringToDate(creditConfigs.getDyccbCreditAbleStartDate(), DateStyle.YYYY_MM_DD);
        if (ableStartDate == null) {
            log.warn("获取东营授信开始日期失败");
            return CheckStatus.WARN;
        }
        if (creditInfo.getCreditAt().after(ableStartDate)) {
            return CheckStatus.PASS;
        }
        processContext.addFact(DecisionInputConstant.FACT_PRE_LEND_CHECK_STATUS, StatusEnum.FAIL);
        lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                .status(StatusEnum.FAIL)
                .retMsg("用户授信日期小于准入授信日期")
                .orderNo(lendForm.getStageOrderNo())
                .useAmt(lendForm.getAmount())
                .build());
        return CheckStatus.UN_PASS;
    }

    @Override
    public boolean ifSupport(LendTransBo lendTransBo) {
        if (BankEnum.DYCCB.name().equals(lendTransBo.getBank())) {
            return true;
        }
        return false;
    }
}
