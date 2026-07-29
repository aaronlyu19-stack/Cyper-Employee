package cn.caijiajia.channelcore.enums.access;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 撞库结果枚举类
 *
 * @author 黄士民
 * @date 2024/12/25 14:40
 */
@Getter
@AllArgsConstructor
public enum AccessResultEnum {

    /**
     * 撞库通过
     */
    P("撞库通过"),

    R("撞库拒绝");


    private String desc;
}
