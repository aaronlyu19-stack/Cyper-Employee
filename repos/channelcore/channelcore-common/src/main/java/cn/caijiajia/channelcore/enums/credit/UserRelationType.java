package cn.caijiajia.channelcore.enums.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户关系类型枚举
 *
 * @author wangtaotao
 * @date 2025/7/27 14:45
 */
@Getter
@AllArgsConstructor
public enum UserRelationType {

    /**
     * 父母
     */
    USER_RELATION_PARENT("父母"),

    /**
     * 子女
     */
    USER_RELATION_CHILD("子女"),

    /**
     * 家人
     */
    USER_RELATION_FAMILY("家人"),

    /**
     * 配偶
     */
    USER_RELATION_SPOUSE("配偶"),

    /**
     * 其他非直系亲属
     */
    USER_RELATION_RELATIVES("其他非直系亲属"),

    /**
     * 朋友
     */
    USER_RELATION_FRIEND("朋友"),

    /**
     * 同事
     */
    USER_RELATION_COLLEAGUE("同事"),

    /**
     * 同学
     */
    USER_RELATION_STUDENT("同学"),

    /**
     * 兄弟姐妹
     */
    USER_RELATION_BRO_SIS("兄弟姐妹"),

    /**
     * 其他
     */
    USER_RELATION_OTHER("其他"),

    ;

    /**
     * 关系描述
     */
    private final String description;
}
