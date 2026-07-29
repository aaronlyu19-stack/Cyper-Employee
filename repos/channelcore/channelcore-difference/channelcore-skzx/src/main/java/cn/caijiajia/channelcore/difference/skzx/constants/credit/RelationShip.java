package cn.caijiajia.channelcore.difference.skzx.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 联系人关系
 10 父母
 20 配偶
 30 子女
 40 亲戚
 50 同学
 60 同事
 70 朋友
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/1
 */
@Getter
@AllArgsConstructor
public enum RelationShip {

    /**
     * 父母
     */
    PARENT("10", "USER_RELATION_PARENT"),
    /**
     * 配偶
     */
    SPOUSE("20", "USER_RELATION_SPOUSE"),
    /**
     * 子女
     */
    CHILDREN("30", "USER_RELATION_CHILD"),
    /**
     * 同事
     */
    COLLEAGUE("60", "USER_RELATION_COLLEAGUE"),
    /**
     * 朋友
     */
    FRIEND("70", "USER_RELATION_FRIEND"),
    /**
     * 同学
     */
    OTHER("50", "USER_RELATION_STUDENT"),
    /**
     * 亲戚
     */
    RELATIVE("40", "USER_RELATION_RELATIVES"),

    ;

    private final String code;
    private final String relation;

    public static boolean isClosed(String code) {
        return PARENT.getCode().equals(code) || SPOUSE.getCode().equals(code) || CHILDREN.getCode().equals(code);
    }

    public static RelationShip valueFrom(String code) {
        return Arrays.stream(RelationShip.values())
                .filter(relationShip -> relationShip.getCode().equals(code))
                .findFirst()
                .orElse(OTHER);
    }
}
