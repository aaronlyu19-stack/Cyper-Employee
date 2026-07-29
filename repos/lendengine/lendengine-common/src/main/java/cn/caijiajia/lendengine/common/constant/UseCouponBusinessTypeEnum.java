package cn.caijiajia.lendengine.common.constant;

/**
 * @author 黄昊
 * @date 2024/6/18 4:32 PM
 */
public enum UseCouponBusinessTypeEnum {

    STORE_PAY("DCP商城交易", "dcpTransCouponFilterServiceImpl"),
    ECOM_PAY("DCP商城交易-new", "dcpTransCouponFilterServiceImpl"),
    FLASH_PAY("闪付交易", "flashPayCouponFliterServiceImpl"),
    // api渠道走还呗相同逻辑
    API_PAY("api渠道交易", "hbPayCouponFilterServiceImpl"),
    HB_PAY("还呗借款", "hbPayCouponFilterServiceImpl");

    private String businessTypeName;

    private String beanName;

    UseCouponBusinessTypeEnum(String businessTypeName, String beanName) {

        this.businessTypeName = businessTypeName;
        this.beanName = beanName;
    }

    public String getBusinessTypeName() {
        return businessTypeName;
    }

    public String getBeanName() {
        return beanName;
    }

}
