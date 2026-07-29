package cn.caijiajia.hbloandeal.bo.card;

import lombok.*;

/**
 * 切换卡不试算配置
 *
 * @author 陈烨婷
 * @date 2023/6/5 10:20 上午
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardNoTrailConfig {

    /**
     * 灰度开关
     */
    private boolean exchangeCardNoTrail = false;

}
