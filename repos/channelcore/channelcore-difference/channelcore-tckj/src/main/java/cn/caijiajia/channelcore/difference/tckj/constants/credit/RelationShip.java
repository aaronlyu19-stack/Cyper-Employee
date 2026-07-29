package cn.caijiajia.channelcore.difference.tckj.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 联系人关系
 * 父母 0 ；
 * 配偶 1 ；
 * 子女 2
 * 同事 6；
 * 朋友 7 ；
 * 其他 9 ；
 * 亲戚 10
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/1
 */
@Getter
@AllArgsConstructor
public enum RelationShip {

    /**
     * 父母 0
     */
    PARENT("0", "父母"),
    /**
     * 配偶 1
     */
    SPOUSE("1", "夫妻"),
    /**
     * 子女 2
     */
    CHILDREN("2", "家人"),
    /**
     * 同事 6
     */
    COLLEAGUE("6", "其他"),
    /**
     * 朋友 7
     */
    FRIEND("7", "其他"),
    /**
     * 其他 9
     */
    OTHER("9", "其他"),
    /**
     * 亲戚 10
     */
    RELATIVE("10", "其他"),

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
                .orElse(null);
    }
}
