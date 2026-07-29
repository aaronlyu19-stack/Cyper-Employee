package cn.caijiajia.customeroperation.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 功能描述：信息分类枚举
 *
 * @author 刘豪
 * @date 2024/5/2 10:06
 */
@AllArgsConstructor
@Getter
public enum TemplateTypeEnum {
    /**
     * 信息分类枚举
     */
    BASIC("BASIC", "基本信息"),
    ID_CARD("ID_CARD", "身份证信息"),
    MOBILE("MOBILE", "联系人信息"),
    JOB("JOB", "工作信息"),
    ADDRESS("ADDRESS", "地址信息"),
    CONTACT("CONTACT", "号码信息"),
    COMPANY("COMPANY", "企业信息"),
    CARD("CARD", "银行卡信息"),
    ASSET("ASSET", "资产信息"),
    IMAGE_DATA("IMAGE_DATA", "影像信息"),
    JUDICIAL("JUDICIAL", "司法信息"),
    ACCOUNT("ACCOUNT", "账户信息"),
    CONTRACT("CONTRACT", "协议信息"),
    LOAN("LOAN", "借贷信息"),
    PAYMENT("PAYMENT", "支付签约信息"),
    VIP("VIP", "会员权益"),
    MESSAGE("MESSAGE", "触达信息"),
    ;


    private final String code;
    private final String desc;

    /**
     * 检查给定的代码字符串是否存在于TemplateTypeEnum的枚举常量中。
     *
     * @param code 要检查的代码字符串
     * @return 如果代码字符串存在于枚举常量中，则返回true；否则返回false。
     */
    public static boolean codeExist(String code) {
        try {
            // 尝试将代码字符串转换为TemplateTypeEnum的枚举常量
            TemplateTypeEnum.valueOf(TemplateTypeEnum.class, code);
            return true;
        } catch (IllegalArgumentException ex) {
            // 如果代码字符串不存在于枚举常量中，捕获异常并返回false
            return false;
        }
    }

}
