package cn.caijiajia.feecalculator.common.constant;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 分期子成分枚举
 */
@Getter
@AllArgsConstructor
public enum SubComponentsEnum {

    // 切点内子保费
    WARRANTY_FEE_IN(ComponentsEnum.WARRANTY_FEE),
    // 切点外子保费
    WARRANTY_FEE_OUT(ComponentsEnum.WARRANTY_FEE);

    // 对应父成分
    private ComponentsEnum parentComponents;

}
