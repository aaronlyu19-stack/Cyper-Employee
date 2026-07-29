package cn.caijiajia.fundcore.service.fundcore.lend.beforecheck;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.lendcheck.CheckResult;
import cn.caijiajia.fundcore.bo.lendcheck.LendBeforeCheckContext;
import cn.caijiajia.fundcore.configuration.Configs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 中融信托校验利率
 *
 * @author yuboyang
 * @date 2023/2/7
 */
@Service
@Slf4j
public class CreditRateSizeLBChecker implements CommonLendBeforeChecker {


    @Autowired
    private Configs configs;

    private static final String RATE_CHECK_RESP_MSG = "申请利率超出限制，申请利率是%s，限制利率%s";
    private static final String RATE_CHECK_RESP_CODE = "RATE_CHECK_002";
    private static final String LEND_BEFORE_CHECK_RATE_SIZE = "lendBeforeCheckRateSize";


    @Override
    public CheckResult check(LendTransBo lendTransBo, LendBeforeCheckContext context) {
        LendForm lendForm = lendTransBo.getLendForm();
        BigDecimal annualFeeRate = lendForm.getAnnualFeeRate();
        List<String> bankAndRates = configs.getBankAssetidList().get(LEND_BEFORE_CHECK_RATE_SIZE);
        List<String> checkRateList = bankAndRates.stream()
                .filter(bankAndRate -> (bankAndRate.substring(0, bankAndRate.indexOf("=")).equals(lendTransBo.getBank())))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(checkRateList)) {
            log.info("利率检查配置读取为空:{}", checkRateList);
            return null;
        }
        for (String checkRateBank : checkRateList) {
            BigDecimal limitRate = new BigDecimal(checkRateBank.substring(checkRateBank.indexOf("=") + 1));
            int flag = convert(annualFeeRate, true).compareTo(convert(limitRate, true));
            if (annualFeeRate == null || flag >= 0) {
                return CheckResult.builder()
                        .result(false)
                        .code(RATE_CHECK_RESP_CODE)
                        .msg(String.format(RATE_CHECK_RESP_MSG, annualFeeRate.toPlainString(), limitRate.toPlainString()))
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
}
