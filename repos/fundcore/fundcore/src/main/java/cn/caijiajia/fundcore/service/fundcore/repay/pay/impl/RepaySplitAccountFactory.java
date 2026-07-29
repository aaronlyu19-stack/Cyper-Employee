package cn.caijiajia.fundcore.service.fundcore.repay.pay.impl;

import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepaySplitAccountService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RepaySplitAccountFactory {

    @Autowired
    private List<IRepaySplitAccountService> repaySplitAccountServices;
    @Autowired
    private DefaultRepaySplitAccountService defaultRepaySplitAccountService;
    @Autowired
    private RepaySplitAccountStandardServiceImpl splitAccountStandardService;

    public IRepaySplitAccountService findConcreteService(String bank) {
        return ServiceSupportUtils.getAnalysisService(repaySplitAccountServices, BankEnum.valueOf(bank), null);
    }

    public IRepaySplitAccountService findOrDefault(String bank) {
        return ServiceSupportUtils.getAnalysisService(repaySplitAccountServices, BankEnum.valueOf(bank), splitAccountStandardService);
    }
}
