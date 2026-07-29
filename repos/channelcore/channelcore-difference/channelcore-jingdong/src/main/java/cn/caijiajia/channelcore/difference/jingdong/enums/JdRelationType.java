package cn.caijiajia.channelcore.difference.jingdong.enums;

import cn.caijiajia.channelcore.enums.credit.UserRelationType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 京东联系人关系映射
 *
 * @author wangtaotao
 * @date 2025/7/27 14:45
 */
@Getter
@AllArgsConstructor
public enum JdRelationType {

    /**
     * PARENT: 父母
     */
    RELATION_PARENT("PARENT", UserRelationType.USER_RELATION_PARENT),
    /**
     * SPOUSE: 配偶
     */
    RELATION_SPOUSE("SPOUSE", UserRelationType.USER_RELATION_SPOUSE),
    /**
     * CHILDREN: 子女
     */
    RELATION_CHILDREN("CHILDREN", UserRelationType.USER_RELATION_CHILD),
    /**
     * KINSMAN: 亲戚
     */
    RELATION_KINSMAN("KINSMAN", UserRelationType.USER_RELATION_FAMILY),
    /**
     * CLASSMATE: 同学
     */
    RELATION_CLASSMATE("CLASSMATE", UserRelationType.USER_RELATION_STUDENT),
    /**
     * COLLEAGUE: 同事
     */
    RELATION_COLLEAGUE("COLLEAGUE", UserRelationType.USER_RELATION_COLLEAGUE),
    /**
     * FRIEND: 朋友
     */
    RELATION_FRIEND("FRIEND", UserRelationType.USER_RELATION_FRIEND),

    ;
    /**
     * 关系类型编码
     */
    private final String code;
    /**
     * 关系类型映射
     */
    private final UserRelationType relationShip;

    /**
     * 关系类型编码转换
     *
     * @param code 关系类型编码
     * @return 关系类型映射
     */
    public static UserRelationType relationShipConvert(String code) {
        return Arrays.stream(JdRelationType.values())
                .filter(relationType -> relationType.getCode().equals(code))
                .findFirst()
                .map(JdRelationType::getRelationShip)
                .orElse(UserRelationType.USER_RELATION_OTHER);
    }
}
