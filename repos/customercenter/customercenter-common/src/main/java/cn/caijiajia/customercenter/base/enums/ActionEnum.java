package cn.caijiajia.customercenter.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 客户数据操作枚举
 * 新建/更新/追加/删除
 *
 * @author 林选伟
 * @date 2024/5/2 14:16
 */
@AllArgsConstructor
@Getter
public enum ActionEnum {
    UPDATE("更新"),
    CUSTOMER_CREATE("客户创建"),
    CUSTOMER_PRE_CREATE("客户预创建"),
    CUSTOMER_REALNAME("客户实名"),
    CUSTOMER_REALNAME_REJECTED("客户实名被拒"),
    CUSTOMER_UPDATE("客户信息更新"),
    CUSTOMER_EDUCATION("客户学历更新"),
    CUSTOMER_CERTIFICATE_UPDATE("客户证件信息更新"),
    CUSTOMER_BLOCK("客户管制"),
    CUSTOMER_UNBLOCK("客户解除管制"),
    CUSTOMER_CLOSE("客户注销"),
    CUSTOMER_DELETE("客户删除"),
    CUSTOMER_CONTACT("新增客户联系人"),
    CUSTOMER_MOBILE("新增客户手机号"),
    CUSTOMER_MOBILE_UPDATE("修改客户手机号"),
    CUSTOMER_ADDRESS("新增客户联系地址"),
    CUSTOMER_WORK("新增客户工作信息"),
    CUSTOMER_PROPERTY("新增客户资产信息"),
    CUSTOMER_COMPANY("新增客户公司信息"),
    CUSTOMER_HOUSE_INFO("新增客户房产信息"),
    CUSTOMER_HOUSING_FUND_INFO("新增客户公积金信息"),
    CUSTOMER_HOUSING_FUND_INFO_UPDATE("修改客户公积金信息"),
    CUSTOMER_INSURANCE_INFO("新增客户保险信息"),
    CUSTOMER_VEHICLE_INFO("新增客户车辆信息"),
    CUSTOMER_VEHICLE_INFO_UPDATE("修改客户车辆信息");
    // 描述
    private final String desc;
}
