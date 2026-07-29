package cn.caijiajia.hbloandeal.bo.configs;

import lombok.*;

/**
 * @author zhuoLing2298
 * @description LocationSelectedRuleConfig
 * @date 2021/10/30 10:42 下午
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationSelectedRuleConfig {

    /** 默认选中下标 **/
    private Integer defaultIndex;

    /** 随机开始下标 **/
    private Integer startIndex;

    /** 随机结束下标 **/
    private Integer endIndex;
}
