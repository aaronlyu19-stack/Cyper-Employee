package cn.caijiajia.fundcore.service.fundcore.credit;

import cn.caijiajia.fundcore.service.fundcore.credit.impl.CommonCustomerLevelServiceImpl;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author liuchenglong
 * @date 2021/09/16 上午10:13
 */
@Component
@RequiredArgsConstructor
public class CustomerLevelServiceFactory {

    private final List<ICustomerLevelService> customerServiceList;

    private final CommonCustomerLevelServiceImpl commonCustomerLevelService;

    public ICustomerLevelService getCustomerLevelService(String bank) {
        return ServiceSupportUtils.getAnalysisService(customerServiceList, BankEnum.valueOf(bank), commonCustomerLevelService);
    }
}
