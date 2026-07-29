package cn.caijiajia.fundcore.service.fundcore.credit.availablelimit;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.AccountInfoResp;
import cn.caijiajia.fundcore.bo.credit.CreditLimitBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.AccountLimitQueryService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Slf4j
@SupportBank(value = BankEnum.FOCUS_LOAN_XD)
public class FocusLoanXdCreditLimitQueryService implements ICreditLimitService {

    @Autowired
    private AccountLimitQueryService accountLimitQueryService;

    @Autowired
    private CreditInfoService creditInfoService;

    /**
     * 直接刷新额度即可
     *
     * @param bank
     * @param uid
     * @param amount
     * @param assetId
     * @return
     */
    @Override
    public CreditLimitBo getCreditLimit(String bank, String uid, BigDecimal amount, String assetId) {
        CreditInfo creditInfo = creditInfoService.querySuccessCreditInfo(CreditInfoCondition.builder()
                .uid(uid).bank(bank)
                .assetId(assetId).build());
        AccountInfoResp accountInfoResp = queryFocusLoanXdCreditLimit(creditInfo);

        return CreditLimitBo.builder()
                .creditLimit(new BigDecimal(accountInfoResp.getApproveAmount()))
                .creditAvailableLimit(new BigDecimal(accountInfoResp.getAvailAmount()))
                .build();
    }

    @Override
    public void availableLimitRecovery(String bank, String uid, BigDecimal amount, String assetId) {
        CreditInfo creditInfo = creditInfoService.querySuccessCreditInfo(CreditInfoCondition.builder()
                .uid(uid).bank(bank)
                .assetId(assetId).build());
        queryFocusLoanXdCreditLimit(creditInfo);
    }

    @Override
    public void availableLimitDraw(String bank, String uid, BigDecimal amount, String assetId) {
        availableLimitRecovery(bank, uid, amount, assetId);
    }

    @Override
    public void availableLimitRefresh(String bank, String uid, BigDecimal amount, String assetId) {
        availableLimitRecovery(bank, uid, amount, assetId);
    }

    private AccountInfoResp queryFocusLoanXdCreditLimit(CreditInfo creditInfo) {

        return accountLimitQueryService.getAccountInfo(creditInfo);
    }
}
