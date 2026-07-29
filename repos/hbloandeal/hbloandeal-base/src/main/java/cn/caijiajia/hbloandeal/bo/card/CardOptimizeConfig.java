package cn.caijiajia.hbloandeal.bo.card;

import lombok.*;

/**
 * 卡列表优化配置
 *
 * @author 陈烨婷
 * @date 2023/6/5 10:20 上午
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardOptimizeConfig {

    /**
     * 灰度开关
     */
    private boolean cardOptimizeSwitch = false;

}
