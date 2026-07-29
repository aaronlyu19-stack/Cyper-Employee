package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 文件类型
 */
@Getter
@AllArgsConstructor
public enum FileTypeEnum {

    BUYBACK("回购"),

    ;

    private String desc;

}
