package cn.sunline.feignclient.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 资产打标-标签组类型
 *
 * @author wangtaotao
 * @date 2020/4/29
 */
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
