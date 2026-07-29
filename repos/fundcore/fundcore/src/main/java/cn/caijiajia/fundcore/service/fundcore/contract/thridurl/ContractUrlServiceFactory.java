package cn.caijiajia.fundcore.service.fundcore.contract.thridurl;

import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class ContractUrlServiceFactory {
    @Autowired
    private List<IContractUrlService> contractThridUrlServices;

    public IContractUrlService getService(String bank) {
        return ServiceSupportUtils.getAnalysisService(contractThridUrlServices, BankEnum.valueOf(bank), null);
    }

}
