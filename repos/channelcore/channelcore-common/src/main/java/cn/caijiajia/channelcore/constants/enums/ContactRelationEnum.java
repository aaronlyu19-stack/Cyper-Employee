package cn.caijiajia.channelcore.constants.enums;

import java.util.HashMap;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;

/**
 * 联系人关系枚举
 * @author xiayu
 */

public enum ContactRelationEnum {
    USER_RELATION_SELF("本人"),
    USER_RELATION_FAMILY("家人"),
    USER_RELATION_FRIEND("朋友"),
    USER_RELATION_COLLEAGUE("同事"),
    USER_RELATION_SPOUSE("配偶"),
    USER_RELATION_OTHER("其他");

    private static final Map<String, ContactRelationEnum> USER_RELATION_MAP = new HashMap();
    private final String desc;

    public static ContactRelationEnum covertUserRelation(String userRelation) {
        return (ContactRelationEnum)USER_RELATION_MAP.get(userRelation);
    }

    public static boolean checkIsExist(String relation) {
        return StringUtils.isNotBlank(relation) && USER_RELATION_MAP.containsKey(relation);
    }

    public String getDesc() {
        return this.desc;
    }

    private ContactRelationEnum(String desc) {
        this.desc = desc;
    }

    static {
        ContactRelationEnum[] var0 = values();
        int var1 = var0.length;

        for(int var2 = 0; var2 < var1; ++var2) {
            ContactRelationEnum relation = var0[var2];
            USER_RELATION_MAP.put(relation.getDesc(), relation);
        }

    }
}
