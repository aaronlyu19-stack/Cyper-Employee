package cn.caijiajia.loancore.function.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * desc: 子担保费收取方式
 *
 * @author 1+7
 * @date 2024/8/2 1:52 PM
 */
@AllArgsConstructor
@Getter
public enum SubGuaranteeFeeCalcMethod {
    /**
     * 按差额收取
     */
    DIFFERENCE("按差额收取"),

    ;

    private String desc;

}
