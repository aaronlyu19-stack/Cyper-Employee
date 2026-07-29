package cn.caijiajia.channelcoreapi.integration.fundconfig.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundPartner;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.convertor.FundConfigMapping;
import cn.caijiajia.channelcoreapi.domain.fundcore.FundConfigFundPartnerBO;
import cn.caijiajia.channelcoreapi.domain.fundcore.FundConfigLendConfigBO;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.fundconfig.IFundConfigDelegator;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author 黄士民
 * @date 2025/3/5 14:10
 */
@Service
public class HbFundConfigDelegator extends BaseHbDelegator implements IFundConfigDelegator {

    @Autowired
    private FundWorkshopConfigClient fundWorkshopConfigClient;

    @Override
    protected String callError() {
        return CallError.CALL_FUND_CONFIG_ERROR.getMsg();
    }


    @Override
    public List<FundConfigFundPartnerBO> fundPartnerList() {
        return super.apply(() -> {
            final List<FundConfigFundPartner> allFundPartners = fundWorkshopConfigClient.getAllFundPartners();
            return FundConfigMapping.INSTANCE.convertFundConfigFundPartnerBO(allFundPartners);
        });
    }

    @Override
    public FundConfigLendConfigBO getLendConfig(String bank, String assetId) {
        return super.apply(() -> {
            final FundConfigLendConfig lendConfig = fundWorkshopConfigClient.getLendConfig(bank, assetId);
            return FundConfigMapping.INSTANCE.convertFundConfigLendConfigBO(lendConfig);
        });
    }

    @Override
    public FundConfigFundPartnerBO getFundPartnerConfig(String bank, String assetId) {
        return super.apply(() -> {
            final FundConfigFundPartner fundConfigFundPartner = fundWorkshopConfigClient.getFundPartnerConfig(bank, assetId);
            return FundConfigMapping.INSTANCE.convertFundConfigFundPartnerBO(fundConfigFundPartner);
        });
    }
}
