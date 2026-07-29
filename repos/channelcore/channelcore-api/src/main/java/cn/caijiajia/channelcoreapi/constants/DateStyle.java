package cn.caijiajia.channelcoreapi.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 日期格式
 *
 * @author liuchenglong
 * @date 2025-02-26 18:31
 */
@Getter
@AllArgsConstructor
public enum DateStyle {

    YYYY_MM_DD_HH_MM("yyyy-MM-dd HH:mm"),
    YYYY_MM_DD_HH_MM_SS("yyyy-MM-dd HH:mm:ss"),


    ;

    private final String pattern;


}
