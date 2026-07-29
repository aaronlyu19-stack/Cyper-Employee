package cn.caijiajia.loancore.component.bo.cutday;

import cn.caijiajia.loancore.common.type.Indicator;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/8/14 11:28 AM
 */
@Getter
@Setter
@Accessors(chain = true)
public class BuybackConfig {

    /**
     * 回购天数
     */
    private Integer buybackDays;

    /**
     * 是否回购
     */
    private Indicator supportBuyback;

}
