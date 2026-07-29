package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author : wangzhicheng
 * @create 2023/1/10 11:50 AM
 */
@Getter
@AllArgsConstructor
public enum ReviewResultEnum {
    CONSISTENT(0, "一致"),
    INCONSISTENT(1, "不一致");

    private int code;
    private String desc;
}
