package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * tc金额值类型
 */
@Getter
@AllArgsConstructor
public enum ComponentValueType {

    PRE,
    POST,
    CHANGE;
}
