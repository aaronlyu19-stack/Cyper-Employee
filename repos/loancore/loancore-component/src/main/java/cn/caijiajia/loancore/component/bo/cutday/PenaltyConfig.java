package cn.caijiajia.loancore.component.bo.cutday;

import cn.caijiajia.loancore.config.parameter.bean.PenParameter;
import lombok.*;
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
public class PenaltyConfig {

    /**
     * 罚息参数配置
     */
    private PenParameter penParameter;
    /**
     * 宽限期
     */
    private Integer penGraceDays;

}
