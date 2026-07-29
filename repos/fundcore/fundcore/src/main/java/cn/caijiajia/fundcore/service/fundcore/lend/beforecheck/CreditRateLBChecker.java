package cn.caijiajia.fundcore.service.fundcore.lend.beforecheck;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.lendcheck.CheckResult;
import cn.caijiajia.fundcore.bo.lendcheck.LendBeforeCheckContext;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class CreditRateLBChecker implements CommonLendBeforeChecker {


    @Autowired
    private Configs configs;

    private static final String LIMIT_CHECK_RESP_MSG = "资方利率和申请利率不一致，申请利率是%s，资方利率是%s";
    private static final String LIMIT_CHECK_RESP_CODE = "RATE_CHECK_001";
    private static final String LEND_BEFORE_CHECK_RATE = "lendBeforeCheckRate";


    @Override
    public CheckResult check(LendTransBo lendTransBo, LendBeforeCheckContext context) {
        CreditInfo creditInfo = context.getCreditInfo();
        if (support(lendTransBo.getBank())) {
            LendForm lendForm = lendTransBo.getLendForm();
            BigDecimal annualFeeRate = lendForm.getAnnualFeeRate();
            if (creditInfo.getFundInterestRate() == null) {
                return CheckResult.builder()
                        .result(false)
                        .code(LIMIT_CHECK_RESP_CODE)
                        .msg(String.format(LIMIT_CHECK_RESP_MSG, annualFeeRate.toPlainString(), "null"))
                        .build();
            }
            if (convert(annualFeeRate, true).compareTo(convert(creditInfo.getFundInterestRate(), false)) != 0) {
                return CheckResult.builder()
                        .result(false)
                        .code(LIMIT_CHECK_RESP_CODE)
                        .msg(String.format(LIMIT_CHECK_RESP_MSG, annualFeeRate.toPlainString(), creditInfo.getFundInterestRate().toPlainString()))
                        .build();
            }
        }
        return null;
    }

    private BigDecimal convert(BigDecimal bigDecimal, boolean ifDivide) {
        if (ifDivide) {
            return bigDecimal.divide(new BigDecimal(100), 4, RoundingMode.HALF_UP);
        }
        return bigDecimal.setScale(4, RoundingMode.HALF_UP);
    }


    private boolean support(String bank) {
        return configs.getBankAssetidList().containsKey(LEND_BEFORE_CHECK_RATE) && configs.getBankAssetidList().get(LEND_BEFORE_CHECK_RATE).contains(bank);
    }


}
