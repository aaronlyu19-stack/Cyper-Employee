package cn.caijiajia.fundcore.service.standard.credit.check;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerCardService;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerCardInfoBo;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.bo.CreditBeforeCheckResult;
import com.alibaba.fastjson.JSONArray;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_CREDIT_CHECK_STATUS;

/**
 * 放款卡检查
 *
 * @author zengxiaojie
 */
@Service
public class LendCardSupportBankCheckServiceImpl extends AbstractCreditBeforeCheckService {

    @Autowired
    private FundCoreCustomerCardService fundCoreCustomerCardService;

    @Autowired
    private Configs configs;

    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    public CreditBeforeCheckResult check(LendTransBo lendTransBo) {
        CustomerCardInfoBo cardByCardNo = fundCoreCustomerCardService.getCardByCardNo(lendTransBo.getUid(), lendTransBo.getLendForm().getCreditCardNo(), false, true);
        String bankName = Optional.ofNullable(cardByCardNo).map(CustomerCardInfoBo::getBankName).orElse(null);
        JSONArray supportedBanks = configs.getCardSupportBanks().getJSONArray(lendTransBo.getBank());
        if (CollectionUtils.isNotEmpty(supportedBanks) && !supportedBanks.contains(bankName)) {
            // 根据策略，输出流程下一步状态
            Pair<String, String> creditCheckStatus = Pair.of(FACT_CREDIT_CHECK_STATUS, StatusEnum.FAIL.name());
            CreditBeforeCheckResult creditCheckResult = buildCreditBeforeCheckResult(lendTransBo, getBizFlowStatus(), creditCheckStatus, "放款银行卡不支持");
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
            if (creditInfo != null && CREDIT_SUCCESS_STATUS.contains(creditInfo.getCreditStatus())) {
                creditCheckResult.setNeedChangeCreditStatus(YesNoEnum.NO);
            }
            return creditCheckResult;
        }

        return buildCreditBeforeCheckResult(lendTransBo, BizFlowFactsConstants.BIZ_FLOW_SUCCESS_STATUS, null, null);
    }

    @Override
    public String getCheckItemName() {
        return "cardSupportBank";
    }
}
