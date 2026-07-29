package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.impl;

import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.IBizCacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 资金配置中心「FundsPartner」
 *
 * @author fuxiaofei
 */
@Service
public class BizCacheGatherFundsPartnerFromFundConfigImpl implements IBizCacheService<String, Map<String, FundsPartner>> {

    @Autowired
    private Configs configs;

    @Override
    public Map<String, FundsPartner> fetch(String bizSerial) {
        return configs.getFundsPartnerConfig();
    }

    @Override
    public LendBizCacheEnum cacheEnum() {
        return LendBizCacheEnum.FUNDS_PARTNER_FROM_FUND_CONFIG;
    }
}
