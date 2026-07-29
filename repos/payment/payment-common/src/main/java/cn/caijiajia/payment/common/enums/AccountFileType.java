package cn.caijiajia.payment.common.enums;

import lombok.Getter;

/**
 * 账户文件类型
 *
 * @author: wuqingwu
 * @create: 2025/05/07 14:43
 */
@Getter
public enum AccountFileType {
    BUSINESS_LICENSE("营业执照"),
    ID_CARD_FRONT("身份证正面"),
    ID_CARD_BACK("身份证反面"),
    ;

    private String desc;

    AccountFileType(String desc) {
        this.desc = desc;
    }
}

