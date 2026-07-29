package cn.caijiajia.channelcore.openapi.constant.dxm;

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
public enum DxmMarriage {

    /**
     * 单身
     */
    MARRIAGED_01("01", ApplyMarriageEnum.UN_MARRIAGED),

    /**
     * 未婚
     */
    MARRIAGED_02("02", ApplyMarriageEnum.UN_MARRIAGED),

    /**
     * 已婚
     */
    MARRIAGED_03("03", ApplyMarriageEnum.MARRIAGED),

    /**
     * 离异
     */
    MARRIAGED_04("04", ApplyMarriageEnum.OTHERS),

    /**
     * 丧偶
     */
    MARRIAGED_05("05", ApplyMarriageEnum.OTHERS),

    ;


    private final String code;
    private final ApplyMarriageEnum applyMarriageEnum;

    public static DxmMarriage valueFrom(String code) {
        return Arrays.stream(DxmMarriage.values())
                .filter(marriage -> marriage.getCode().equals(code))
                .findFirst()
                .orElse(MARRIAGED_04);
    }

}
