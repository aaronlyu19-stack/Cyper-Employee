package cn.caijiajia.channelcore.openapi.constant.xykd;

import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 婚姻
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
    MARRIAGED("2", ApplyMarriageEnum.MARRIAGED),
    /**
     * 未婚
     */
    UN_MARRIAGED("1", ApplyMarriageEnum.UN_MARRIAGED),
    /**
     * 离异
     */
    DIVORCE("3", ApplyMarriageEnum.OTHERS),
    /**
     * 其他
     */
    OTHERS("4", ApplyMarriageEnum.OTHERS);;

    private final String code;
    private final ApplyMarriageEnum applyMarriageEnum;

    public static Marriage valueFrom(String code) {
        return Arrays.stream(Marriage.values())
                .filter(marriage -> marriage.getCode().equals(code))
                .findFirst()
                .orElse(OTHERS);
    }

}
