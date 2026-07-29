package cn.caijiajia.customercenter.customer.enums;

import lombok.Getter;

/**
 * 校验项枚举
 *
 * @author 付晓飞
 * @date 2024/4/25 11:26 上午
 */
@Getter
public enum VerifyItemEnum {

    /**
     * 校验项
     */
    CERTIFICATE_NO("certificateNoVerify", "证件号校验项"),
    CERTIFICATE_NO_EXIST("certificateNoExistVerify", "证件号已存在校验项"),
    USER_EXIST("userExistVerify", "用户存在校验项"),
    SOURCE_APPLICATION_VERIFY("sourceApplicationVerify", "来源系统校验"),
    CUSTOMER_REALNAMED_VERIFY("customerRealnamedVerify", "用户已经实名校验"),
    CUSTOMER_TEMPLATE_VERIFY("customerTemplateVerify", "客户模板校验"),
    ;
    /**
     * 校验项 bean 名称
     */
    private final String beanName;

    /**
     * 校验项描述
     */
    private final String desc;

    VerifyItemEnum(String beanName, String desc) {
        this.beanName = beanName;
        this.desc = desc;
    }
}
