package cn.caijiajia.channelcore.openapi.constant.xykd;

import cn.caijiajia.channelcore.enums.credit.UserRelationType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 联系人关系
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/1
 */
@Getter
@AllArgsConstructor
public enum RelationShip {

    /**
     * 1: 父母
     */
    PARENT("1", UserRelationType.USER_RELATION_PARENT),
    /**
     * 2: 配偶
     */
    SPOUSE("2", UserRelationType.USER_RELATION_SPOUSE),
    /**
     * 3: 子女
     */
    CHILDREN("3", UserRelationType.USER_RELATION_CHILD),
    /**
     * 4: 朋友
     */
    FRIEND("4", UserRelationType.USER_RELATION_FRIEND),
    /**
     * 5: 同事
     */
    COLLEAGUE("5", UserRelationType.USER_RELATION_COLLEAGUE),
    /**
     * 6: 亲属
     */
    RELATIVE("6", UserRelationType.USER_RELATION_FAMILY),
    /**
     * 9: 其他
     */
    OTHER("9", UserRelationType.USER_RELATION_OTHER),

    ;

    /**
     * 关系类型编码
     */
    private final String code;
    /**
     * 关系类型映射
     */
    private final UserRelationType relation;

    /**
     * 根据编码获取关系类型
     *
     * @param code 关系类型编码
     * @return 关系类型映射
     */
    public static UserRelationType valueFrom(String code) {
        return Arrays.stream(RelationShip.values())
                .filter(relationShip -> relationShip.getCode().equals(code))
                .findFirst()
                .map(RelationShip::getRelation)
                .orElse(UserRelationType.USER_RELATION_OTHER);
    }
}
