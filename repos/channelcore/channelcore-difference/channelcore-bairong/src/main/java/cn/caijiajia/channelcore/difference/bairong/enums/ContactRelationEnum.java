package cn.caijiajia.channelcore.difference.bairong.enums;

import cn.caijiajia.channelcore.enums.credit.UserRelationType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum ContactRelationEnum {

    /**
     * 80001: 父亲
     */
    RELATION_80001("80001", UserRelationType.USER_RELATION_PARENT),
    /**
     * 80002: 母亲
     */
    RELATION_80002("80002", UserRelationType.USER_RELATION_PARENT),
    /**
     * 80003: 配偶
     */
    RELATION_80003("80003", UserRelationType.USER_RELATION_SPOUSE),
    /**
     * 90001: 朋友
     */
    RELATION_90001("90001", UserRelationType.USER_RELATION_FRIEND),
    /**
     * 90002: 同事
     */
    RELATION_90002("90002", UserRelationType.USER_RELATION_COLLEAGUE),
    /**
     * 90003: 兄弟
     */
    RELATION_90003("90003", UserRelationType.USER_RELATION_BRO_SIS),
    /**
     * 90004: 姐妹
     */
    RELATION_90004("90004", UserRelationType.USER_RELATION_BRO_SIS),
    /**
     * 90005: 其他
     */
    RELATION_90005("90005", UserRelationType.USER_RELATION_OTHER),
    /**
     * 90006: 父母
     */
    RELATION_90006("90006", UserRelationType.USER_RELATION_PARENT),
    /**
     * 90007: 配偶
     */
    RELATION_90007("90007", UserRelationType.USER_RELATION_SPOUSE),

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
        return Arrays.stream(ContactRelationEnum.values())
                .filter(relationType -> relationType.getCode().equals(code))
                .findFirst()
                .map(ContactRelationEnum::getRelationShip)
                .orElse(UserRelationType.USER_RELATION_OTHER);
    }
}
