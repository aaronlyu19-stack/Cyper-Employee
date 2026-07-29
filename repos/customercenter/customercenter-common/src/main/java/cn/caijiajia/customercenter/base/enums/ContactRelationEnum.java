package cn.caijiajia.customercenter.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 号码联系人关系枚举定义
 *
 * @author 黄士民
 * @date 2024/5/8 17:06
 */
@Getter
@AllArgsConstructor
public enum ContactRelationEnum {

    /**
     * 联系人关系枚举
     */
    USER_RELATION_SELF("本人"),
    USER_RELATION_PARENT("父母"),
    USER_RELATION_CHILD("子女"),
    USER_RELATION_FAMILY("家人"),
    USER_RELATION_SPOUSE("配偶"),
    USER_RELATION_RELATIVES("其他非直系亲属"),
    USER_RELATION_FRIEND("朋友"),
    USER_RELATION_COLLEAGUE("同事"),
    USER_RELATION_STUDENT("同学"),
    USER_RELATION_BRO_SIS("兄弟姐妹"),
    USER_RELATION_OTHER("其他"),
    ;

    /**
     * 号码关系枚举
     */
    private static final Map<String, ContactRelationEnum> USER_RELATION_MAP = new HashMap<>();

    static {
        for (ContactRelationEnum relation : ContactRelationEnum.values()) {
            USER_RELATION_MAP.put(relation.getDesc(), relation);
            USER_RELATION_MAP.put(relation.name(), relation);
        }
        USER_RELATION_MAP.put("夫妻", USER_RELATION_SPOUSE);
        USER_RELATION_MAP.put("兄弟", USER_RELATION_BRO_SIS);
        USER_RELATION_MAP.put("姐妹", USER_RELATION_BRO_SIS);
        USER_RELATION_MAP.put("其他亲属", USER_RELATION_RELATIVES);
        USER_RELATION_MAP.put("亲戚", USER_RELATION_RELATIVES);
        USER_RELATION_MAP.put("父亲", USER_RELATION_PARENT);
        USER_RELATION_MAP.put("父", USER_RELATION_PARENT);
        USER_RELATION_MAP.put("母亲", USER_RELATION_PARENT);
        USER_RELATION_MAP.put("母", USER_RELATION_PARENT);

    }

    /**
     * 关系描述
     */
    private final String desc;

    /**
     * 转换枚举
     *
     * @param userRelation 用户关系描述
     * @return 转换的枚举
     */
    public static ContactRelationEnum covertUserRelation(String userRelation) {
        return USER_RELATION_MAP.get(userRelation);
    }

    /**
     * 转换枚举
     *
     * @param userRelation 用户关系描述
     * @return 转换的枚举
     */
    public static ContactRelationEnum covertUserRelationDefaultOther(String userRelation) {
        ContactRelationEnum relationEnum = USER_RELATION_MAP.get(userRelation);
        return relationEnum == null ? USER_RELATION_OTHER : relationEnum;
    }

    /**
     * 判断关系定义是否存在
     *
     * @param relation 关系
     * @return 判断是否存在
     */
    public static boolean checkIsExist(String relation) {
        return StringUtils.isNotBlank(relation) && USER_RELATION_MAP.containsKey(relation);
    }
}
