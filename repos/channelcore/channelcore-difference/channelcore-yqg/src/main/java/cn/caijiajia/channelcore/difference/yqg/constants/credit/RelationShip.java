package cn.caijiajia.channelcore.difference.yqg.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 联系人关系
 第一紧急联系人关系：父母、配偶、兄弟、姐妹
 第二紧急联系人关系：同事、朋友、其他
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
    PARENT("父母", "USER_RELATION_PARENT"),
    /**
     * 配偶
     */
    SPOUSE("配偶", "USER_RELATION_SPOUSE"),
    /**
     * 兄弟
     */
    BROTHER("兄弟", "USER_RELATION_BRO_SIS"),
    /**
     * 姐妹
     */
    SISTERS("姐妹", "USER_RELATION_BRO_SIS"),
    /**
     * 同事
     */
    COLLEAGUE("同事", "USER_RELATION_COLLEAGUE"),
    /**
     * 朋友
     */
    FRIEND("朋友", "USER_RELATION_FRIEND"),
    /**
     * 其他
     */
    OTHER("其他", "USER_RELATION_OTHER"),

    ;

    private final String code;
    private final String relation;

    public static boolean isClosed(String code) {
        return PARENT.getCode().equals(code) || SPOUSE.getCode().equals(code) || BROTHER.getCode().equals(code) || SISTERS.getCode().equals(code);
    }

    public static RelationShip valueFrom(String code) {
        return Arrays.stream(RelationShip.values())
                .filter(relationShip -> relationShip.getCode().equals(code))
                .findFirst()
                .orElse(OTHER);
    }
}
