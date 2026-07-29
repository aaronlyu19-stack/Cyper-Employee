package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum  TagKindEnum {

    // 过程标
    PROCESS("P"),
    // 处置标
    HANDLER("H")
    ;

    private String code;
}