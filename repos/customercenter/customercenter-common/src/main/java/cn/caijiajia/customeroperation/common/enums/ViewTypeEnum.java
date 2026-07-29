package cn.caijiajia.customeroperation.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 功能描述：视图分类枚举
 *
 * @author 刘豪
 * @date 2025/12/10 10:06
 */
@AllArgsConstructor
@Getter
public enum ViewTypeEnum {
    /*视图分类枚举
     */
    BASIC("basic", "基本信息"),
    ID_CARD("idcard", "身份证信息"),
    ADDRESS("address", "地址信息"),
    CONTACT("contact", "号码信息"),
    CARD("card", "银行卡信息")
    ;


    private final String code;
    private final String desc;


}
