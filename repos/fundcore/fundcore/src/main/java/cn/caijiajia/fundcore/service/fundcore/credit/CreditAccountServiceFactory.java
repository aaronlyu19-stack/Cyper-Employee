package cn.caijiajia.fundcore.service.fundcore.credit;

import cn.caijiajia.fundcore.service.fundcore.credit.impl.CommonCreditAccountService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CreditAccountServiceFactory {

    @Autowired
    private List<ICreditAccountService> creditAccountServiceList;

    @Autowired
    private CommonCreditAccountService creditAccountService;

    public ICreditAccountService getCreditAccountService(String bank) {
        return ServiceSupportUtils.getAnalysisService(creditAccountServiceList, BankEnum.valueOf(bank), creditAccountService);
    }
}
