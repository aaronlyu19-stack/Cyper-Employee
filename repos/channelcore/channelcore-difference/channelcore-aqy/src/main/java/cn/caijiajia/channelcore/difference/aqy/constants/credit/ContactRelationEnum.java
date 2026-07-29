package cn.caijiajia.channelcore.difference.aqy.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 联系人关心枚举
 *
 * @author wangtaotao
 */

@Getter
@AllArgsConstructor
public enum ContactRelationEnum {
    /**
     * 配偶
     */
    RELATION01("配偶"),
    /**
     * 父母
     */
    RELATION02("父母"),
    /**
     * 子女
     */
    RELATION03("子女"),
    /**
     * 兄弟
     */
    RELATION04("兄弟"),
    /**
     * 姐妹
     */
    RELATION05("姐妹"),
    /**
     * 朋友
     */
    RELATION06("朋友"),
    /**
     * 其他
     */
    RELATION07("其他");

    private final String desc;
}
