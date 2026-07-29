package cn.caijiajia.fundcore.service.configmigration;

import cn.caijiajia.fundcore.enums.BizSupportEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DefaultConfigurationService extends ConfigurationService {


    @Override
    public boolean isDarkness(String bank, String assetId, String bizType) {

        //只支持放款黑暗期，还款黑暗期
        if (!BizSupportEnum.LEND.name().equals(bizType) && !BizSupportEnum.REPAY.name().equals(bizType)) {

        }

        return false;
    }


}
