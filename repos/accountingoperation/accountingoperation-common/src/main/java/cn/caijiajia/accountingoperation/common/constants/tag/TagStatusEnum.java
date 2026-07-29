package cn.caijiajia.accountingoperation.common.constants.tag;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author maxinyu
 * @description:
 * @date 2023-09-13 15:19
 */
@AllArgsConstructor
@Getter
public enum TagStatusEnum {
    INIT("初始"),
    SUCCEED("成功"),
    FAILED("失败");
    private String desc;
}
