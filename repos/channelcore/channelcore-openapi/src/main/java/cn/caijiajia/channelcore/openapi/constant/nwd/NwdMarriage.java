package cn.caijiajia.channelcore.openapi.constant.nwd;

import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 婚姻
 * 1：未婚，
 * 2：已婚，
 * 3：丧偶，
 * 4：离异，
 * 5：其他
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/1
 */
@Getter
@AllArgsConstructor
public enum NwdMarriage {

    /**
     * 未婚
     */
    UN_MARRIAGED("1", ApplyMarriageEnum.UN_MARRIAGED),
    /**
     * 已婚
     */
    MARRIAGED("2", ApplyMarriageEnum.MARRIAGED),
    /**
     * 丧偶
     */
    DIVORCE("3", ApplyMarriageEnum.OTHERS),
    /**
     * 离异
     */
    DIVORCE_1("4", ApplyMarriageEnum.OTHERS),
    /**
     * 其他
     */
    OTHERS("5", ApplyMarriageEnum.OTHERS);

    private final String code;
    private final ApplyMarriageEnum applyMarriageEnum;

    /**
     * string转换为婚姻类型枚举
     * @param code code
     * @return NwdMarriage
     */
    public static NwdMarriage valueFrom(String code) {
        return Arrays.stream(NwdMarriage.values())
                .filter(marriage -> marriage.getCode().equals(code))
                .findFirst()
                .orElse(OTHERS);
    }

}
