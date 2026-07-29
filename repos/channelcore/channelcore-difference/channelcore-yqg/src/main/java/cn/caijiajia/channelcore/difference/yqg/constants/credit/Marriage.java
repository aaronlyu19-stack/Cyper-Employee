package cn.caijiajia.channelcore.difference.yqg.constants.credit;

import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 1-已婚, 2-未婚, 3-离异, 4-丧偶, 5-再婚, 6-未知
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
    MARRIAGED("1", ApplyMarriageEnum.MARRIAGED),
    /**
     * 未婚
     */
    UN_MARRIAGED("2", ApplyMarriageEnum.UN_MARRIAGED),
    /**
     * 离异
     */
    DIVORCE("3", ApplyMarriageEnum.OTHERS),
    /**
     * 丧偶
     */
    BEREAVE("4", ApplyMarriageEnum.OTHERS),
    /**
     * 再婚
     */
    REMARRY("5", ApplyMarriageEnum.OTHERS),
    /**
     * 其他
     */
    OTHERS("6", ApplyMarriageEnum.OTHERS);;

    private final String code;
    private final ApplyMarriageEnum applyMarriageEnum;

    public static Marriage valueFrom(String code) {
        return Arrays.stream(Marriage.values())
                .filter(marriage -> marriage.getCode().equals(code))
                .findFirst()
                .orElse(OTHERS);
    }

}
