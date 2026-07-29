package cn.caijiajia.fundcore.service.fundcore.lend.trial.impl;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.AccountInfoResp;
import cn.caijiajia.fundcore.bo.obtaindata.AnnualInterestReq;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.InputItemReqResolverService;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.CommonAnnualInterestRateService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 通过资方可用额度查询接口获取对客年化利率
 */
@SupportBank(value = BankEnum.ZYXJBANK)
@Slf4j
@Service
public class ZyxjBankAnnualInterestRate extends CommonAnnualInterestRateService {
    @Autowired
    private InputItemReqResolverService inputItemReqResolverService;
    @Autowired
    private CreditInfoService creditInfoService;

    /**
     * 通过资方可用额度查询接口获取对客年化利率
     *
     * @param req 试算请求req
     * @return 年化利率
     */
    @Override
    public String getAnnualInterestRate(AnnualInterestReq req) {
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(req.getUid()).bank(req.getBank())
                .assetId(req.getAssetId()).build());
        List<String> creditStatusEnumList = Arrays.asList(CreditStatusEnum.SUCCESS.name(), CreditStatusEnum.AUTHORIZED.name());
        if (creditInfo == null || !creditStatusEnumList.contains(creditInfo.getCreditStatus())) {
            return null;
        }
        AccountInfoResp accountInfoResp = inputItemReqResolverService.queryFundCreditAcctInfo(creditInfo);
        if (accountInfoResp != null && accountInfoResp.getFundInterestRate() != null) {
            return accountInfoResp.getFundInterestRate().toString();
        }
        return null;
    }
}
