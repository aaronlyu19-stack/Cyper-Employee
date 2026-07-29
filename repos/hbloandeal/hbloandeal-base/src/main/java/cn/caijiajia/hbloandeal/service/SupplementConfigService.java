package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbapplycollector.common.vo.loan.supplement.LoanSupplementItem;
import cn.caijiajia.hbloandeal.bo.SupplementInLoaningConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class SupplementConfigService {


    @Autowired
    private Configs configs;

    public SupplementInLoaningConfig getSupplementInLoaningConfig(BlockSupplementInfoType blockSupplementInfoType) {
        LoanSupplementItem loanSupplementItem = getLoanSupplementItem(blockSupplementInfoType);
        if (loanSupplementItem == null) {
            return null;
        }

        Map<LoanSupplementItem, SupplementInLoaningConfig> supplementInLoaningConfig = configs.getSupplementInLoaningConfig();
        return supplementInLoaningConfig.get(loanSupplementItem);
    }

    public LoanSupplementItem getLoanSupplementItem(BlockSupplementInfoType blockSupplementInfoType) {
        Map<LoanSupplementItem, List<BlockSupplementInfoType>> loanSupplementItemMap = configs.getLoanSupplementItemTypeMap();
        return loanSupplementItemMap.entrySet().stream()
                .filter(entry -> entry.getValue().contains(blockSupplementInfoType))
                .findFirst().map(Map.Entry::getKey).orElse(null);
    }

}
