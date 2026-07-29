package cn.caijiajia.lendengine.service.lend.v3.bizflow.util;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class AssetIdFilterFunctions {

    /**
     * todo : 权益资方利率校验是否需要剔除
     * @return true: 滤除；false: 通过
     */
    public boolean filterByStageAndAnnualFeeRate(String bankAssetId, Integer stage, String annualFeeRateStr, FundConfigLendConfig lendConfig, String uid, Map<String, Object> logMap) {
        LinkedHashMap<String, Object> lendLogMap = new LinkedHashMap<>();
        boolean flag = AssetIdFilterUtils.filterByStageAndAnnualFeeRate(bankAssetId, stage, annualFeeRateStr, lendConfig, lendLogMap);
        if (flag) {
            logMap.put(bankAssetId, lendLogMap);
        }
        return flag;
    }

}
