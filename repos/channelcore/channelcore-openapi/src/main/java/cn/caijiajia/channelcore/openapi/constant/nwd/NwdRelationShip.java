package cn.caijiajia.channelcore.openapi.constant.nwd;

import cn.caijiajia.channelcore.enums.credit.UserRelationType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 你我贷联系人关系
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/1
 */
@Getter
@AllArgsConstructor
public enum NwdRelationShip {

    /**
     * 1: 父亲
     */
    FATHER("1", UserRelationType.USER_RELATION_PARENT),
    /**
     * 2: 母亲
     */
    MOTHER("2", UserRelationType.USER_RELATION_PARENT),
    /**
     * 3: 配偶
     */
    SPOUSE("3", UserRelationType.USER_RELATION_SPOUSE),
    /**
     * 4: 儿子
     */
    SON("4", UserRelationType.USER_RELATION_CHILD),
    /**
     * 5: 女儿
     */
    DAUGHTER("5", UserRelationType.USER_RELATION_CHILD),
    /**
     * 6: 哥哥
     */
    ELDER_BROTHER("6", UserRelationType.USER_RELATION_BRO_SIS),
    /**
     * 7: 弟弟
     */
    YOUNGER_BROTHER("7", UserRelationType.USER_RELATION_BRO_SIS),
    /**
     * 8: 姐姐
     */
    ELDER_SISTER("8", UserRelationType.USER_RELATION_BRO_SIS),
    /**
     * 9: 妹妹
     */
    YOUNGER_SISTER("9", UserRelationType.USER_RELATION_BRO_SIS),
    /**
     * 10: 同事
     */
    COLLEAGUE("10", UserRelationType.USER_RELATION_COLLEAGUE),
    /**
     * 11: 朋友
     */
    FRIEND("11", UserRelationType.USER_RELATION_FRIEND),
    /**
     * 12: 同学
     */
    CLASSMATE("12", UserRelationType.USER_RELATION_STUDENT),
    /**
     * 13: 其它
     */
    OTHER("13", UserRelationType.USER_RELATION_OTHER),
    /**
     * 15: 其他亲属
     */
    OTHER_RELATIVES("15", UserRelationType.USER_RELATION_RELATIVES),
    /**
     * 20: 子女
     */
    CHILDREN("20", UserRelationType.USER_RELATION_CHILD),
    /**
     * 21: 兄弟
     */
    BROTHER("21", UserRelationType.USER_RELATION_BRO_SIS),
    /**
     * 22: 姐妹
     */
    SISTER("22", UserRelationType.USER_RELATION_BRO_SIS),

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
        return Arrays.stream(NwdRelationShip.values())
                .filter(relationType -> relationType.getCode().equals(code))
                .findFirst()
                .map(NwdRelationShip::getRelationShip)
                .orElse(UserRelationType.USER_RELATION_OTHER);
    }
}
