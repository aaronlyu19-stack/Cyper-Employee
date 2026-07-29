package cn.caijiajia.hbloandeal.borrow.bo;

import lombok.*;

import java.util.Map;

/**
 * @Author: zhaoyakun
 * @CreateTime: 2019-07-12 15:43
 * @Description:
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendEngineMinLendAmountConfig {
    private String lendingTips;
    private String defaultTips;
    // key:资方名 value:最低额度
    private Map<String, Integer> minLendAmountConfigMap;

}
