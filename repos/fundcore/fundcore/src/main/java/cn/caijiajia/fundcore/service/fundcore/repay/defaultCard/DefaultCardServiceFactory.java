package cn.caijiajia.fundcore.service.fundcore.repay.defaultCard;

import cn.caijiajia.fundcore.service.fundcore.repay.defaultCard.imp.DefaultCardServiceImpl;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DefaultCardServiceFactory {

    @Autowired
    private List<DefaultCardService> services;
    @Autowired
    private DefaultCardServiceImpl defaultCardService;

    public DefaultCardService getService(String bank) {
        return ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(bank), defaultCardService);
    }
}
