package cn.caijiajia.channelcore.openapi.constant.htjr;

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
public enum HtjrMarriage {


    /**
     * 未婚
     */
    MARRIAGED_01("SINGLE", ApplyMarriageEnum.UN_MARRIAGED),

    /**
     * 已婚
     */
    MARRIAGED_02("MARRIED", ApplyMarriageEnum.MARRIAGED),

    /**
     * 离异
     */
    MARRIAGED_03("DIVORCED", ApplyMarriageEnum.OTHERS),

    ;


    private final String code;
    private final ApplyMarriageEnum applyMarriageEnum;

    /**
     * 根据代码值获取对应的婚姻状况枚举项。
     *
     * 本方法通过遍历所有婚姻状况枚举项，找到代码匹配的枚举项。如果找不到匹配的枚举项，则返回默认的婚姻状况枚举项MARRIAGED_03。
     * 这种方法的设计允许在代码中引入新的婚姻状况枚举项而不需要修改此方法，提高了代码的可维护性。
     *
     * @param code 婚姻状况的代码值，用于查找匹配的枚举项。
     * @return 对应于给定代码的婚姻状况枚举项，如果找不到，则返回默认枚举项MARRIAGED_03。
     */
    public static HtjrMarriage valueFrom(String code) {
        // 使用流式编程遍历所有婚姻状况枚举项
        return Arrays.stream(HtjrMarriage.values())
                // 筛选出代码与输入参数匹配的枚举项
                .filter(marriage -> marriage.getCode().equals(code))
                // 获取第一个匹配的枚举项，如果不存在则返回默认值
                .findFirst()
                .orElse(MARRIAGED_03);
    }


}
