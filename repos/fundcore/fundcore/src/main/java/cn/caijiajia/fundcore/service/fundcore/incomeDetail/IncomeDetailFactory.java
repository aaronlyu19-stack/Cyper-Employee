package cn.caijiajia.fundcore.service.fundcore.incomeDetail;

import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class IncomeDetailFactory {

    @Autowired
    private List<IncomeDetailService> incomeDetailServiceList;

    public IncomeDetailService findIncomeDetailService(BankEnum bank){
        return ServiceSupportUtils.getAnalysisService(incomeDetailServiceList,bank);
    }
}
