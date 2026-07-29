package cn.caijiajia.channelcore.openapi.constant.ksqb;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 操作系统类型
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbOSType {
    ANDROID("安卓"),
    iOS("iOS"),

    ;

    private String desc;

}
