package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 资金模式
 * @author liangboran
 **/
@Getter
@AllArgsConstructor
public enum LightAssetLoanFundModeEnum {

    /**
     * 常规模式
     */
    NORMAL,

    /**
     * 24+权益模式
     */
    BENEFIT,

    /**
     * AMC模式
     */
    AMC;
}
