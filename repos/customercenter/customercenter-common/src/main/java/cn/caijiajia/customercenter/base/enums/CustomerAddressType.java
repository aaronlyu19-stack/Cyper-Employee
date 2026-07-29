package cn.caijiajia.customercenter.base.enums;

import lombok.Getter;

/**
 * 客户地址类型枚举
 *
 * @author 付晓飞
 * @date 2024/5/17 3:24 下午
 */
@Getter
public enum CustomerAddressType {

    // 申请LBS地址、借款LBS地址、户籍地址、工作单位地址、通讯地址、居住地址、联系地址
    APPLY_LBS_ADDRESS("申请LBS地址"),
    LEND_LBS_ADDRESS("借款LBS地址"),
    SUPPLEMENT_LBS_ADDRESS("补件LBS地址"),
    HOUSEHOLD_ADDRESS("户籍地址"),
    LEND_RESIDENCE_ADDRESS("借款居住地址"),
    WORK_ADDRESS("工作地址"),
    WORK_COMPANY_ADDRESS("工作单位地址"),
    COMMUNICATION_ADDRESS("通讯地址"),
    RESIDENCE_ADDRESS("居住地址"),
    CONTACT_ADDRESS("联系地址"),
    ;

    CustomerAddressType(String desc) {
        this.desc = desc;
    }

    /**
     * 描述
     */
    private final String desc;
}
