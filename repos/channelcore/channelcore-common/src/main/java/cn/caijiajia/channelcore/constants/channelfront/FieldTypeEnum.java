package cn.caijiajia.channelcore.constants.channelfront;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/4/20 17:34
 */
@Getter
@AllArgsConstructor
public enum FieldTypeEnum {
    INTEGER("Integer"),
    DOUBLE("Double"),
    LONG("Long"),
    BOOLEAN("Boolean"),
    STRING("String"),
    LIST("List"),
    OBJECT("Object"),
    LIST_OBJECT("List<Object>"),
    BIG_DECIMAL("BigDecimal"),
    ;

    private final String desc;

    public static List<FieldTypeEnum> basicFieldTypeList() {
        return Lists.newArrayList(DOUBLE, INTEGER, LONG,BOOLEAN,STRING);
    }
}
