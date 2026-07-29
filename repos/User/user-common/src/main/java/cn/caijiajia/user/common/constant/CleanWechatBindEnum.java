package cn.caijiajia.user.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author gaolong
 * @date 2020/2/26
 */
@Getter
@AllArgsConstructor
public enum CleanWechatBindEnum {

    DELETE("已删除"),
    BIND("绑定"),
    UNTIE("解绑");

    private String desc;

    public static CleanWechatBindEnum changeCleanWechatBind(String type) {
        for (CleanWechatBindEnum cleanWechatBindEnum : CleanWechatBindEnum.values()) {
            if (cleanWechatBindEnum.name().equals(type)) {
                return cleanWechatBindEnum;
            }
        }
        return null;
    }
}
