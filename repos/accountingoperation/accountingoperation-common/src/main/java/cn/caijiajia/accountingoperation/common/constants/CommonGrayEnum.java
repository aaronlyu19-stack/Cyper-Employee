package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: Xia Yu
 * @Description: 灰度开关枚举
 * @Date:Create: in 2024/4/1 15:52
 */
@Getter
@AllArgsConstructor
public enum CommonGrayEnum {
    TRUE("TRUE","全量调用"),
    FALSE("FALSE","不调用"),
    GRAY("GRAY","灰度调用"),
    ;

    private String key;
    private String desc;
}
