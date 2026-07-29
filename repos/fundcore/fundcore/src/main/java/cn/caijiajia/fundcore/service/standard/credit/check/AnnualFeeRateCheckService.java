package cn.caijiajia.fundcore.service.standard.credit.check;


import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.bo.CreditBeforeCheckResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_CREDIT_CHECK_STATUS;

/**
 * 利率检查
 */
@Slf4j
@Service
public class AnnualFeeRateCheckService extends AbstractCreditBeforeCheckService {

    private static final String RATE_CHECK_KEY = "rateCheckKey";
    private static final String RATE_ASSETID_CHECK_KEY = "rateAssetIdCheckKey";
    @Autowired
    private Configs configs;

    @Override
    public CreditBeforeCheckResult check(LendTransBo lendTransBo) {
        if (!checkRatePass(lendTransBo)) {
            // 根据策略，输出流程下一步状态
            log.warn("利率检查失败,uid={}", lendTransBo.getUid());
            Pair<String, String> creditCheckStatus = Pair.of(FACT_CREDIT_CHECK_STATUS, StatusEnum.FAIL.name());
            return buildCreditBeforeCheckResult(lendTransBo, getBizFlowStatus(), creditCheckStatus, "利率检查失败!");
        }
        return buildCreditBeforeCheckResult(lendTransBo, BizFlowFactsConstants.BIZ_FLOW_SUCCESS_STATUS, null, null);
    }

    private boolean checkRatePass(LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        Map<String, Object> bankProperties = configs.getBankProperties().get(lendTransBo.getBank());
        if (bankProperties == null) {
            return true;
        }

        if (!bankProperties.containsKey(RATE_CHECK_KEY) || !bankProperties.containsKey(RATE_ASSETID_CHECK_KEY)) {
            return true;
        }

        List assetids = (List) bankProperties.get(RATE_ASSETID_CHECK_KEY);
        BigDecimal rate = new BigDecimal((String) bankProperties.get(RATE_CHECK_KEY));
        if (assetids.contains(lendForm.getAssetId()) && lendForm.getAnnualFeeRate().compareTo(rate) < 0) {
            return false;
        }
        return true;
    }

    @Override
    public String getCheckItemName() {
        return "annualFeeRate";
    }
}
