package cn.caijiajia.channelcore.difference.jingdong.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum JingdongLoanPurposeEnum {
    DAILY_CONSUMPTION("个人日常消费"),
    DECORATION("装修"),
    TOURISM("旅游"),
    EDUCATION("教育"),
    MEDICAL("医疗"),
    ELECTRIC_APPLIANCES("家用电器"),
    FURNITURE("家具家居"),
    VEHICLE_INSURANCE("车辆保险"),
    HEALTH("健康医疗"),
    WEDDING("婚庆"),
    RENTING_HOUSE("租房"),
    MOBILE_DIGITAL("手机数码");
    private String desc;
}
