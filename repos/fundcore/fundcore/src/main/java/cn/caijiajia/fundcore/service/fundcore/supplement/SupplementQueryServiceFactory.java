package cn.caijiajia.fundcore.service.fundcore.supplement;

import cn.caijiajia.fundcore.service.fundcore.supplement.impl.CommonSupplementQueryServiceImpl;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Auhtor wuhongwei
 * @Date 2022/4/12
 */
@Component
public class SupplementQueryServiceFactory {

    @Autowired
    private List<ISupplementQueryService> supplementQueryServiceList;
    @Autowired
    private CommonSupplementQueryServiceImpl commonSupplementQueryService;


    public ISupplementQueryService getSupplementQueryService(String bank){
        return ServiceSupportUtils.getAnalysisService(supplementQueryServiceList, BankEnum.valueOf(bank), commonSupplementQueryService);
    }
}
