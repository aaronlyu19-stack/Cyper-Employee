package cn.caijiajia.customercenter.customer.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.lang.NonNull;

/**
 * 号码类别枚举
 *
 * @author 黄士民
 * @date 2024/5/15 20:45
 */
@AllArgsConstructor
@Getter
public enum PhoneCategoryEnum {

    /**
     * 座机
     */
    TEL("座机", "0"),
    /**
     * 手机号
     */
    MOBILE("手机号", "-1"),

    ;

    private final String desc;
    private final String start;


    /**
     * 根据号码开头判断座机还是手机号
     *
     * @param phone 手机号
     * @return 返回类别
     */
    public static String covertPhoneCategory(@NonNull String phone) {
        if (phone.startsWith(TEL.start)) {
            return TEL.name();
        }
        return MOBILE.name();
    }
}
