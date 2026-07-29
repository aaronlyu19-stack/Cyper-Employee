package cn.caijiajia.hbloandeal.bo.convenient;

import lombok.*;


/**
 * 极速借款三期频率配置
 *
 * @author gyk
 * @date 2023/11/14 15:06
 */


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConvenientV4FrequencyConfigBo {

    // 还款结果页弹框控制信息
    private Integer repayResultPageFrequency = 3;

    // 提额页弹框控制信息
    private Integer creditLimitPageFrequency = 3;

}
