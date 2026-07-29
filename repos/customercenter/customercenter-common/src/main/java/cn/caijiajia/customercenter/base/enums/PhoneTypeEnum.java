package cn.caijiajia.customercenter.base.enums;

import com.google.common.collect.ImmutableMap;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 号码类型枚举
 *
 * @author 黄士民
 * @date 2024/5/8 16:54
 */
@AllArgsConstructor
@Getter
public enum PhoneTypeEnum {

    /**
     * 个人手机号
     */
    PHONE_TYPE_REGISTER_PHONE("注册手机号"),
    PHONE_TYPE_BANK_RESERVED_PHONE("银行卡预留手机号"),
    PHONE_TYPE_CREDIT_REPORT_PHONE("征信报告手机号"),
    PHONE_TYPE_SELF_PHONE("本人手机号"),
    PHONE_TYPE_SIM_PHONE("设备手机号"),
    /**
     * 联系人相关
     */
    PHONE_TYPE_CONTACTS_1("联系人手机号1"),
    PHONE_TYPE_CONTACTS_2("联系人手机号2"),
    PHONE_TYPE_CONTACTS_3("联系人手机号3"),
    PHONE_TYPE_CONTACTS_4("联系人手机号4"),
    PHONE_TYPE_CONTACTS_OTHER("其他联系人手机号"),
    PHONE_TYPE_CONTACTS_LIST("通讯录手机号"),
    PHONE_TYPE_CALL_LIST("通话记录手机号"),
    PHONE_TYPE_CREDIT_REPORT_PHONE_SPOUSE("征信报告手机号-配偶的"),
    /**
     * 其他相关手机号
     */
    PHONE_TYPE_CREDIT_REPORT_PHONE_FAMILY("征信报告手机号-住宅号码"),
    PHONE_TYPE_CREDIT_REPORT_PHONE_WORK("征信报告手机号-单位号码"),
    PHONE_TYPE_RECIPIENTS_PHONE("收件人手机号"),
    PHONE_TYPE_ASSOCIATED_PHONE("关联手机号"),
    PHONE_TYPE_COMPARE_PHONE("比对手机号"),

    ;

    private String desc;

    /**
     * 号码类型枚举
     */
    private static final Map<String, PhoneTypeEnum> PHONE_TYPE_MAP = new HashMap<>();

    /**
     * 联系人顺位对应联系人类型map
     */
    private static final Map<Integer, PhoneTypeEnum> CONTACT_ORDER_TYPE_MAP;

    static {
        for (PhoneTypeEnum type : PhoneTypeEnum.values()) {
            PHONE_TYPE_MAP.put(type.name(), type);
        }
        // 初始化联系人顺位对应联系人类型map
        CONTACT_ORDER_TYPE_MAP = ImmutableMap.<Integer, PhoneTypeEnum>builder().put(1, PHONE_TYPE_CONTACTS_1)
                .put(2, PHONE_TYPE_CONTACTS_2)
                .put(3, PHONE_TYPE_CONTACTS_3)
                .put(4, PHONE_TYPE_CONTACTS_4)
                .put(99, PHONE_TYPE_CONTACTS_OTHER)
                .build();
    }

    /**
     * 转换号码类型
     *
     * @param phoneType 号码类型
     * @return 号码类型枚举
     */
    public static PhoneTypeEnum of(String phoneType) {
        return PHONE_TYPE_MAP.get(phoneType);
    }

    /**
     * 通过联系人顺位转换号码类型
     *
     * @param contactOrder 联系人顺位
     * @return 号码类型，默认为其他联系人
     */
    public static PhoneTypeEnum valueByContactOrder(int contactOrder) {
        return Optional.ofNullable(CONTACT_ORDER_TYPE_MAP.get(contactOrder)).orElse(PHONE_TYPE_CONTACTS_OTHER);
    }

    /**
     * 校验号码类型是否存在
     *
     * @param phoneType 号码类型
     * @return 是否存在类型
     */
    public static boolean checkIsExist(String phoneType) {
        return StringUtils.isNotBlank(phoneType) && PHONE_TYPE_MAP.containsKey(phoneType);
    }

}
