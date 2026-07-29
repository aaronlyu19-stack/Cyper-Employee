package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 代偿类型
 * @description: CompensateType
 * @author: zfl
 * @create: 2025-09-05 13:57
 **/
@Getter
@AllArgsConstructor
public enum CompensateType {
    TERM("代偿"), LOAN("回购");
    private final String code;
}
