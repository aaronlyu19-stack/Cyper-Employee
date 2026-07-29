package cn.caijiajia.loancore.component.bo.cutday;

import cn.caijiajia.loancore.common.type.Indicator;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/10/29 3:59 PM
 */
@Getter
@Setter
@Accessors(chain = true)
public class CompensateConfig {

    /**
     * 代偿天数
     */
    private Integer compensateDays;

    /**
     * 是否代偿
     */
    private Indicator supportCompensate;
}
