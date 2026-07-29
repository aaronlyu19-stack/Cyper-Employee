package cn.caijiajia.lendengine.configuration;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 推单策略配置
 *
 * @author 付晓飞
 * @date 2025/8/25 10:49
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PushHoldDecisionConf {

    /**
     * 策略执行等待时间
     */
    private int timeoutMilliseconds = 3000;

}
