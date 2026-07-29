package cn.caijiajia.channelcore.openapi.constant.dxm;

import cn.caijiajia.channelcore.enums.credit.UserRelationType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 度小满联系人关系映射
 *
 * @author wangtaotao
 * @date 2025/7/27 14:45
 */
@Getter
@AllArgsConstructor
public enum DxmRelationType {

    /**
     * 配偶
     */
    RELATION_01("配偶", UserRelationType.USER_RELATION_SPOUSE),
    /**
     * 父亲
     */
    RELATION_02("父亲", UserRelationType.USER_RELATION_PARENT),
    /**
     * 母亲
     */
    RELATION_03("母亲", UserRelationType.USER_RELATION_PARENT),
    /**
     * 兄弟姐妹
     */
    RELATION_04("兄弟姐妹", UserRelationType.USER_RELATION_BRO_SIS),
    /**
     * 其他亲属
     */
    RELATION_05("其他亲属", UserRelationType.USER_RELATION_FAMILY),
    /**
     * 子女
     */
    RELATION_06("子女", UserRelationType.USER_RELATION_CHILD),
    /**
     * 父母
     */
    RELATION_07("父母", UserRelationType.USER_RELATION_PARENT),
    /**
     * 亲戚
     */
    RELATION_08("亲戚", UserRelationType.USER_RELATION_FAMILY),
    /**
     * 朋友
     */
    RELATION_09("朋友", UserRelationType.USER_RELATION_FRIEND),
    /**
     * 同事
     */
    RELATION_10("同事", UserRelationType.USER_RELATION_COLLEAGUE),
    /**
     * 01：父
     */
    RELATION_11("01", UserRelationType.USER_RELATION_PARENT),
    /**
     * 02：母
     */
    RELATION_12("02", UserRelationType.USER_RELATION_PARENT),
    /**
     * 03：兄弟姐妹
     */
    RELATION_13("03", UserRelationType.USER_RELATION_BRO_SIS),
    /**
     * 04：子女
     */
    RELATION_14("04", UserRelationType.USER_RELATION_CHILD),
    /**
     * 05：配偶
     */
    RELATION_15("05", UserRelationType.USER_RELATION_SPOUSE),
    /**
     * 06：亲戚
     */
    RELATION_16("06", UserRelationType.USER_RELATION_FAMILY),
    /**
     * 07：同事
     */
    RELATION_17("07", UserRelationType.USER_RELATION_COLLEAGUE),
    /**
     * 08：同学
     */
    RELATION_18("08", UserRelationType.USER_RELATION_STUDENT),
    /**
     * 09：朋友
     */
    RELATION_19("09", UserRelationType.USER_RELATION_FRIEND),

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
        return Arrays.stream(DxmRelationType.values())
                .filter(relationType -> relationType.getCode().equals(code))
                .findFirst()
                .map(DxmRelationType::getRelationShip)
                .orElse(UserRelationType.USER_RELATION_OTHER);
    }
}
