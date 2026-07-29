package cn.caijiajia.channelcore.difference.tckj.constants.http;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2022/10/28 10:22
 */
@Getter
@AllArgsConstructor
public enum BusiTypeEnum {
    SUPPLEMENTS(1,"返回supplements"),
    URL(2,"返回机构url"),
    SMS(3,"返回sms"),
    ;
    private Integer code;
    private String desc;
}
