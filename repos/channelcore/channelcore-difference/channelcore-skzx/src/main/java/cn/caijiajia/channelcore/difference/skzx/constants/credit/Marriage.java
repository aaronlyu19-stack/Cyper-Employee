package cn.caijiajia.channelcore.difference.skzx.constants.credit;

import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 婚姻状况
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/13
 */
@Getter
@AllArgsConstructor
public enum Marriage {


    /**
     * 已婚
     */
    MARRIAGED("10", ApplyMarriageEnum.MARRIAGED),
    /**
     * 未婚
     */
    UN_MARRIAGED("20", ApplyMarriageEnum.UN_MARRIAGED),
    /**
     * 丧偶
     */
    WIDOW("30", ApplyMarriageEnum.OTHERS),
    /**
     * 离异
     */
    DIVORCE("40", ApplyMarriageEnum.OTHERS),
    /**
     * 其他
     */
    OTHERS("90", ApplyMarriageEnum.OTHERS);;

    private final String code;
    private final ApplyMarriageEnum applyMarriageEnum;

    public static Marriage valueFrom(String code) {
        return Arrays.stream(Marriage.values())
                .filter(marriage -> marriage.getCode().equals(code))
                .findFirst()
                .orElse(OTHERS);
    }
}
