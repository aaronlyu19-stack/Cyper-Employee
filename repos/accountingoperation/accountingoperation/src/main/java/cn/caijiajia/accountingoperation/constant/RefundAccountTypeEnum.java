package cn.caijiajia.accountingoperation.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author : wangzhicheng
 * @create 2023/3/20 5:32 PM
 */
@Getter
@AllArgsConstructor
public enum RefundAccountTypeEnum {
    PUBLIC("对公"),
    PRIVATE("对私");

    private String desc;
}
