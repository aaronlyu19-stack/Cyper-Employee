package cn.caijiajia.fundcore.service.fundcore.contract.multi;

import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class MultiContractUrlServiceFactory {
    @Autowired
    private List<MultiContractUrlService> multiContractUrlServices;

    @Autowired
    private CommonMultiContractUrlService commonMultiContractUrlService;

    public MultiContractUrlService getService(String bank) {
        return ServiceSupportUtils.getAnalysisService(multiContractUrlServices, BankEnum.valueOf(bank), commonMultiContractUrlService);
    }

}
