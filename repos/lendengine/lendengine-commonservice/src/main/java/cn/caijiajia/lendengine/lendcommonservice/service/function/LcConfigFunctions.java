package cn.caijiajia.lendengine.lendcommonservice.service.function;

import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LogMonitorUtil;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;


/**
 * @author handian
 */
@Slf4j
@Component
public class LcConfigFunctions {

    @Autowired
    private LcConfigs lcConfigs;

    private static final String W_5000 = "5000";
    private static final int W_5000_INT = 50000000;

    private final String BOTTOM_BANK = "ZYB-ZYB";

    /**
     * 重-实时排期
     *
     * @return  重资产排期结果
     */

    public Map<String, String> getWeNaScheduleFundsLimitWithLogMonitor() {
        Map<String, String> tcWeNaAssetMap = lcConfigs.getTcWeNaAssetMapNew();
        if (MapUtils.isEmpty(tcWeNaAssetMap)) {
            tcWeNaAssetMap = Optional.ofNullable(tcWeNaAssetMap).orElseGet(HashMap::new);
            tcWeNaAssetMap.put(BankEnum.ZYB.name(), W_5000);
            Map<String, String> finalTcWeNaAssetMap = tcWeNaAssetMap;
            LELog.warn(log, null, () -> LogPayLoad.of("维纳资金排期结果为空，取默认值", finalTcWeNaAssetMap));
            LogMonitorUtil.log(LogMonitorUtil.LOG_MONITOR_WDNA_SCHEDULE_LIMIT, () -> {
                Map<String, Object> jsonMap = new HashMap<>();
                jsonMap.put("times", 1);
                return jsonMap;
            });
        }
        return tcWeNaAssetMap;
    }


    public Map<String, String> getWeNaScheduleFundsLimit() {
        return lcConfigs.getTcWeNaAssetMapNew();
    }

    /**
     * 维纳排期兜底逻辑
     * @param tcWeNaAssetMap    维纳排期
     * @return Map<String, Integer> 兜底后的维纳排期
     */
    public Map<String, Integer> weNaScheduleFundsLimitBottom(Map<String, Integer> tcWeNaAssetMap) {
        tcWeNaAssetMap = Optional.ofNullable(tcWeNaAssetMap).orElseGet(HashMap::new);
        tcWeNaAssetMap.put(BOTTOM_BANK, W_5000_INT);
        Map<String, Integer> finalTcWeNaAssetMap = tcWeNaAssetMap;
        LELog.warn(log, null, () -> LogPayLoad.of("维纳资金排期结果为空，取默认值", finalTcWeNaAssetMap));
        LogMonitorUtil.log(LogMonitorUtil.LOG_MONITOR_WDNA_SCHEDULE_LIMIT, () -> {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            return jsonMap;
        });
        return tcWeNaAssetMap;
    }

}
