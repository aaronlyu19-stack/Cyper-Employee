package cn.caijiajia.customercenter.operation.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 功能描述: 处理状态枚举
 *
 * @author 陈敬轩
 * @date 2024/5/2 10:06
 */
@AllArgsConstructor
@Getter
public enum HandleStatusEnum {

    SUCCESS("处理成功"),
    FAIL("处理失败"),
    ;
    private final String desc;


}
