package cn.caijiajia.customercenter.base.enums;

import cn.caijiajia.customercenter.base.resp.customer.*;
import lombok.Getter;

/**
 * 客户信息类型
 *
 * @author 付晓飞
 * @date 2024/5/15 7:47 下午
 */
@Getter
public enum CustomerInfoType {

    /**
     * 对应数据信息：{@link CustomerMainDto}
     */
    MAIN_INFO("客户主要信息"),
    /**
     * 对应数据信息：{@link CustomerChannelDto}
     */
    CHANNEL_INFO("客户渠道信息"),
    /**
     * 对应数据信息：{@link CustomerContactDto}
     */
    CONTACT_INFO("客户联系人信息"),
    /**
     * 对应数据信息：{@link CustomerWorkDto}
     */
    WORK_INFO("客户工作信息"),
    /**
     * 对应数据信息：{@link CustomerEducationDto}
     */
    EDUCATION_INFO("客户学历信息"),
    /**
     * 对应数据信息：{@link CustomerAddressDto}
     */
    ADDRESS_INFO("客户地址信息"),
    /**
     * 对应数据信息：{@link CustomerMobileDto}
     */
    MOBILE_INFO("客户号码信息"),
    /**
     * 对应数据信息：{@link CustomerMainDto#certificateBackId} {@link CustomerMainDto#certificateFrontId}
     */
    IMAGE_INFO("客户证件影像信息"),
    ;

    CustomerInfoType(String desc) {
        this.desc = desc;
    }

    /**
     * 描述
     */
    private String desc;
}
