package cn.caijiajia.hbloandeal.bo.earlysettle;

import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * 提前结清规则按钮
 *
 * @author cyt
 * @date 2023/6/19 5:28 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EarlySettleRuleConfig {
    private boolean openSwitch = false;
    private long featureTimeOut;
    private String bizFlowKey;
}
