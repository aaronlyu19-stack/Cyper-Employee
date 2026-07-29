package cn.caijiajia.loancore.component.bo.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 日志告警相关配置
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class LogMonitorConfigBo {

    /**
     * 告警阈值
     * key：LogMonitorKeyEnum.key
     * val:阈值
     */
    private Map<String, BigDecimal> diffLimit;

    /**
     * 告警模式：
     * key：
     * @see cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum#key
     * valye:
     * @see cn.caijiajia.feecalculator.service.constant.MonitorModeEnum
     */
    private Map<String, String> monitorModeMap;

}
