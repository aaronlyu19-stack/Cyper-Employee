package cn.caijiajia.hbloandeal.service.lendv4;

import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

import static cn.caijiajia.hbloandeal.common.constants.CommonConstants.DEFAULT_CONFIG;

/**
 * 借款金额管理
 *
 * @author gyk
 * @date 2022/10/31 2:35 PM
 */
@Slf4j
@Service
public class LoanAmountService {

    @Autowired
    private Configs configs;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    /**
     * 构建借款单位
     *
     * @param loanLifeToken 借款生命周期
     * @param bizType       业务类型
     * @return 借款单位
     */
    public Integer buildAmountUnit(String loanLifeToken, String bizType) {
        Map<String, Map<String, Integer>> lendAmountUnitConfig = configs.getLendAmountUnitConfig();
        try {
            String productCd = lendV2CacheService.queryProductCd(loanLifeToken);
            if (StringUtil.isNullOrEmpty(productCd)) {
                productCd = DEFAULT_CONFIG;
            }
            Map<String, Integer> unitMap = lendAmountUnitConfig.get(productCd);
            if (MapUtils.isEmpty(unitMap)) {
                unitMap = lendAmountUnitConfig.get(DEFAULT_CONFIG);
            }
            return unitMap.get(bizType) != null ? unitMap.get(bizType) : unitMap.get(DEFAULT_CONFIG);
        } catch (Exception e) {
            log.error("构建借款金额单位异常:loanLifeToken-{},bizType-{}", loanLifeToken, bizType);
        }
        return lendAmountUnitConfig.get(DEFAULT_CONFIG).get(DEFAULT_CONFIG);
    }
}
