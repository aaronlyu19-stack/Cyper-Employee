package cn.caijiajia.fundcore.service.fundcore.contract.notify;

import cn.caijiajia.fundcore.service.fundcore.contract.notify.impl.CommonContractNotifyService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Auhtor wuhongwei
 * @Date 2022/4/17
 */
@Slf4j
@Component
public class ContractNotifyServiceFactory {

    @Autowired
    private CommonContractNotifyService commonContractNotifyService;

    @Autowired
    private List<IContractNotifyService> contractNotifyServiceList;

    public IContractNotifyService findConcreteService(String bank) {
        return ServiceSupportUtils.getAnalysisService(contractNotifyServiceList, BankEnum.valueOf(bank), commonContractNotifyService);
    }
}
