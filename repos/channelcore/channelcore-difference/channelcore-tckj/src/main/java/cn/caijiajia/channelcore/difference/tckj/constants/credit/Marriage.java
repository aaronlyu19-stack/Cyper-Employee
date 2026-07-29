package cn.caijiajia.channelcore.difference.tckj.constants.credit;

import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 婚姻
 * 0 未婚
 * 1 已婚
 * 3 离异
 * 8 其他
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/1
 */
@Getter
@AllArgsConstructor
public enum Marriage {

    /**
     * 已婚
     */
    MARRIAGED(1, ApplyMarriageEnum.MARRIAGED),
    /**
     * 未婚
     */
    UN_MARRIAGED(0, ApplyMarriageEnum.UN_MARRIAGED),
    /**
     * 离异
     */
    DIVORCE(3, ApplyMarriageEnum.OTHERS),
    /**
     * 其他
     */
    OTHERS(8, ApplyMarriageEnum.OTHERS);;

    private final Integer code;
    private final ApplyMarriageEnum applyMarriageEnum;

    public static Marriage valueFrom(Integer code) {
        return Arrays.stream(Marriage.values())
                .filter(marriage -> marriage.getCode().equals(code))
                .findFirst()
                .orElse(OTHERS);
    }

}
