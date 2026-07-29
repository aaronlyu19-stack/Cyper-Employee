package cn.caijiajia.loancore.component.bo.cutday;

import lombok.*;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/10/25 1:43 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CutDayConfig {

    /**
     * 罚息利率参数
     */
    private PenaltyConfig penaltyConfig;

    /**
     * 代偿配置
     */
    private CompensateConfig compensateConfig;

    /**
     * 回购配置
     */
    private BuybackConfig buybackConfig;



}
