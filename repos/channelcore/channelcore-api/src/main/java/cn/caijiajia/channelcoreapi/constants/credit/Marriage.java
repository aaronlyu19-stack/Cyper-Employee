package cn.caijiajia.channelcoreapi.constants.credit;

import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 婚姻
 *
 * @author wangtaotao
 */
@Getter
@AllArgsConstructor
public enum Marriage {
    /**
     * 已婚
     */
    MARRIAGE(ApplyMarriageEnum.MARRIAGED),
    /**
     * 未婚
     */
    UN_MARRIAGE(ApplyMarriageEnum.UN_MARRIAGED),
    /**
     * 其他
     */
    OTHERS(ApplyMarriageEnum.OTHERS);

    private final ApplyMarriageEnum applyMarriageEnum;

}
