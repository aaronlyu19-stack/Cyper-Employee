package cn.caijiajia.customercenter.customer.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author 黄士民
 * @date 2024/5/16 15:24
 */
@Getter
@AllArgsConstructor
public enum PhoneTypeLatestEnum {

    /**
     * 有效的
     */
    EFFECTIVE("1"),
    /**
     * 失效的
     */
    EXPIRE("0");

    private String num;


}
