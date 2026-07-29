package cn.caijiajia.lendengine.lendapply.service.fund.client;

import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoadInvoke;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 内部类，禁止外部业务使用
 *
 * @author limingliang
 */
@Slf4j
@Service
public class FundConfigClient {

    @Autowired
    private Configs configs;

    public Optional<FundsPartner> fundsPartnerConfig(String bank, String assetId) {
        Map<String, FundsPartner> fundsPartnerMap = fundsPartnerConfig();
        FundsPartner fundsPartner = fundsPartnerMap.get(bank + "-" + assetId);
        return Optional.ofNullable(fundsPartner);
    }

    private Map<String, FundsPartner> fundsPartnerConfig() {
        Map<String, FundsPartner> fundsPartnerMap = configs.getFundsPartnerConfig();
        if (fundsPartnerMap == null) {
            fundsPartnerMap = Maps.newHashMap();
        }
        return fundsPartnerMap;
    }
}
