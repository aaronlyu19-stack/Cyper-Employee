package cn.caijiajia.fundcore.service.fundcore.clearing.helper;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.FundConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;


@Component
public class ClearingConfigHelper {

    @Autowired
    private Configs configs;

    @Autowired
    private FundConfigService fundConfigService;

    public Integer getRepayGracePeriod(String bank,String assetId) {
        Integer graceDay = configs.getFundcoreRepayGracePeriod().get(bank);
        return Optional.ofNullable(graceDay).orElse(fundConfigService.getRepayGracePeriod(bank,assetId));
    }
}
