package cn.caijiajia.fundcore.service.fundcore.lend.beforecheck;

import cn.caijiajia.fundcore.bo.credit.CreditLimitBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.lendcheck.CheckResult;
import cn.caijiajia.fundcore.bo.lendcheck.LendBeforeCheckContext;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.service.fundcore.credit.availablelimit.BankCreditLimitQueryService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * @desc ：授信额度 检查器
 * @auth ：mickey
 * @date ：2023/1/4
 **/
@Service
public class CreditLimitLBChecker implements CommonLendBeforeChecker {
    @Autowired
    private Configs configs;

    private static final String LIMIT_CHECK_RESP_MSG = "超过可用额度，用户可用额度是%s，借款金额是%s";
    private static final String LIMIT_CHECK_RESP_CODE = "LIMIT_CHECK_001";
    private static final String LEND_BEFORE_CHECK_LIMIT = "lendBeforeCheckLimit";

    @Override
    public CheckResult check(LendTransBo lendTransBo, LendBeforeCheckContext context) {
        // 校验额度 ，如果不满足，就返回失败
        if (isNeedCheckAvailableLimit(lendTransBo.getBank())) {
            CreditInfo creditInfo = context.getCreditInfo();

            Integer creditAvailableLimit = Optional.ofNullable(creditInfo).map(CreditInfo::getCreditAvailableLimit).orElse(BigDecimal.ZERO.intValue());
            if (creditAvailableLimit < lendTransBo.getLendForm().getAmount()) {
                return CheckResult.builder()
                        .result(false)
                        .msg(String.format(LIMIT_CHECK_RESP_MSG, MoneyUtil.fen2Yuan(creditAvailableLimit), MoneyUtil.fen2Yuan(lendTransBo.getLendForm().getAmount())))
                        .code(LIMIT_CHECK_RESP_CODE)
                        .build();
            }
        }
        return null;
    }


    private boolean isNeedCheckAvailableLimit(String bank) {
        return configs.getBankAssetidList().containsKey(LEND_BEFORE_CHECK_LIMIT) && configs.getBankAssetidList().get(LEND_BEFORE_CHECK_LIMIT).contains(bank);
    }

}
