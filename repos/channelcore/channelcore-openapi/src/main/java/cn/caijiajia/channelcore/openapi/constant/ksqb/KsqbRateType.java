package cn.caijiajia.channelcore.openapi.constant.ksqb;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 利率类型
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbRateType {
    DAILY("日利率"),
    MONTH("月利率"),
    YEARLY_360("年利率"),
    ;

    private String desc;

}
