package cn.caijiajia.fundcore.service.standard.benefit.handler;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class FundStandardBenefitIncomeHandlerFactory {
    @Autowired
    private List<FundStandardBenefitIncomeHandler> fundStandardBenefitIncomeHandlers;
    @Autowired
    private BaseFundStandardBenefitIncomeHandler baseFundStandardBenefitIncomeHandler;

    public FundStandardBenefitIncomeHandler findHandler(String bank) {
        List<FundStandardBenefitIncomeHandler> collect = fundStandardBenefitIncomeHandlers.stream()
                .filter(porter -> porter.support(bank)).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(collect)) {
            return baseFundStandardBenefitIncomeHandler;
        }
        if (collect.size() > 1) {
            throw new RuntimeException("FundStandardBenefitIncomeHandler存在多个支持" + bank);
        }
        return collect.get(0);
    }

}
